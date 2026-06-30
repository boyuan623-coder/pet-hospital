package com.petclinic.modules.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petclinic.common.exception.BusinessException;
import com.petclinic.modules.config.common.AppointmentStatus;
import com.petclinic.modules.config.common.DoctorWorkStatus;
import com.petclinic.modules.entity.*;
import com.petclinic.modules.mapper.AppointmentMapper;
import com.petclinic.modules.mapper.DoctorScheduleMapper;
import com.petclinic.modules.mapper.PetMapper;
import com.petclinic.modules.service.IAppointmentService;
import com.petclinic.modules.service.IMedicalRecordService;
import com.petclinic.modules.vo.AppointmentPageVO;
import com.petclinic.modules.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl
        extends ServiceImpl<AppointmentMapper, Appointment>
        implements IAppointmentService {

    private final AppointmentMapper appointmentMapper;
    private final DoctorScheduleMapper scheduleMapper;
    private final PetMapper petMapper;
    private final IMedicalRecordService medicalRecordService;
    private final DoctorStatusServiceImpl doctorStatusService;
    private final ISysUserService sysUserService;

    @Value("${appointment.default-fee:50}")
    private BigDecimal defaultFee;


    // ==========================
    // 分页
    // ==========================
    @Override
    public IPage<AppointmentPageVO> pageList(long current, long size, Long doctorId, String petName) {
        Page<AppointmentPageVO> page = new Page<>(current, size);
        return appointmentMapper.selectPage(page, doctorId, petName);
    }

    /**
     * 护士/后台直接创建预约
     * 这里保留“直接确认”的业务逻辑
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void createWithValidate(Appointment appointment) {
        if (appointment.getDoctorId() == null
                || appointment.getPetId() == null
                || appointment.getAppointmentTime() == null) {
            throw new BusinessException("预约参数不完整");
        }

        // 自动补 ownerId
        Pet pet = petMapper.selectById(appointment.getPetId());
        if (pet == null) {
            throw new BusinessException("宠物不存在");
        }
        appointment.setOwnerId(pet.getOwnerId());

        validateBooking(appointment);

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setFee(resolveFee(appointment.getFee()));
        appointment.setCreatedAt(LocalDateTime.now());
        appointment.setUpdatedAt(LocalDateTime.now());
        if (appointment.getIsDeleted() == null) {
            appointment.setIsDeleted(0);
        }

        this.save(appointment);
    }

    // ==========================
    // 核心校验逻辑
    // ==========================
    private void validateBooking(Appointment appointment) {

        Long doctorId = appointment.getDoctorId();
        Long ownerId = appointment.getOwnerId();

        // 统一时间
        LocalDateTime dt = appointment.getAppointmentTime()
                .withSecond(0)
                .withNano(0);

        appointment.setAppointmentTime(dt);

        LocalDate date = dt.toLocalDate();
        LocalTime time = dt.toLocalTime();

        // ==========================
        // 1. 医生状态必须可预约
        // ==========================
        DoctorStatus status = doctorStatusService.getOrInit(doctorId);
        if (status != null && !DoctorWorkStatus.FREE.name().equals(status.getStatus())) {
            throw new BusinessException("医生正在工作中，无法预约");
        }

        // ==========================
        // 2. 必须在排班时间内
        // ==========================
        DoctorSchedule schedule = scheduleMapper.selectOne(
                new LambdaQueryWrapper<DoctorSchedule>()
                        .eq(DoctorSchedule::getDoctorId, doctorId)
                        .eq(DoctorSchedule::getWorkDate, date)
                        .le(DoctorSchedule::getStartTime, time)
                        .gt(DoctorSchedule::getEndTime, time)
                        .last("limit 1")
        );

        if (schedule == null) {
            throw new BusinessException("该时间不在排班内");
        }

        // ==========================
        // ⭐ 3. 新增：主人时间冲突校验（核心）
        // ==========================
        LocalDateTime slotStart = dt;
        LocalDateTime slotEnd = dt.plusMinutes(30);

        Long ownerCount = this.count(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getOwnerId, ownerId)
                        .ge(Appointment::getAppointmentTime, slotStart)
                        .lt(Appointment::getAppointmentTime, slotEnd)
                        .eq(Appointment::getIsDeleted, 0)
                        .notIn(Appointment::getStatus,
                                AppointmentStatus.CANCELLED,
                                AppointmentStatus.EXPIRED)
        );

        if (ownerCount != null && ownerCount > 0) {
            throw new BusinessException("同一时间段您只能预约一位医生");
        }

        // ==========================
        // 4. 原有医生容量校验（保留）
        // ==========================
        long totalMinutes = Duration.between(schedule.getStartTime(), schedule.getEndTime()).toMinutes();
        int totalSlots = (int) (totalMinutes / 30);

        if (totalSlots <= 0) {
            throw new BusinessException("排班时间配置错误");
        }

        int perSlotCapacity = Math.max(1, schedule.getCapacity() / totalSlots);

        long booked = this.count(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getDoctorId, doctorId)
                        .eq(Appointment::getAppointmentTime, dt)
                        .eq(Appointment::getIsDeleted, 0)
                        .notIn(Appointment::getStatus,
                                AppointmentStatus.CANCELLED,
                                AppointmentStatus.EXPIRED)
        );

        if (booked >= perSlotCapacity) {
            throw new BusinessException("该时间段已满");
        }
    }

    // ==========================
    // 宠物主人预约：先占号，待支付
    // ==========================
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long reserve(Appointment appointment) {
        if (appointment.getDoctorId() == null
                || appointment.getPetId() == null
                || appointment.getAppointmentTime() == null) {
            throw new BusinessException("预约参数不完整");
        }

        // 自动补 ownerId
        Pet pet = petMapper.selectById(appointment.getPetId());
        if (pet == null) {
            throw new BusinessException("宠物不存在");
        }
        appointment.setOwnerId(pet.getOwnerId());

        validateBooking(appointment);

        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setFee(resolveFee(appointment.getFee()));
        appointment.setExpireTime(LocalDateTime.now().plusMinutes(15));
        appointment.setCreatedAt(LocalDateTime.now());
        appointment.setUpdatedAt(LocalDateTime.now());
        appointment.setPaidAt(null);
        if (appointment.getIsDeleted() == null) {
            appointment.setIsDeleted(0);
        }

        this.save(appointment);
        return appointment.getId();
    }

    // ==========================
    // 支付
    // ==========================
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void pay(Long appointmentId) {
        Appointment appointment = getById(appointmentId);
        if (appointment == null || Integer.valueOf(1).equals(appointment.getIsDeleted())) {
            throw new BusinessException("预约不存在");
        }

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BusinessException("当前状态不可支付");
        }

        if (appointment.getExpireTime() != null && appointment.getExpireTime().isBefore(LocalDateTime.now())) {
            appointment.setStatus(AppointmentStatus.EXPIRED);
            appointment.setUpdatedAt(LocalDateTime.now());
            updateById(appointment);
            throw new BusinessException("订单已超时");
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setPaidAt(LocalDateTime.now());
        appointment.setUpdatedAt(LocalDateTime.now());

        updateById(appointment);
    }

    // ==========================
    // 完成预约
    // ==========================
    @Override
    public void finishAppointment(Long appointmentId) {
        Appointment appointment = getById(appointmentId);

        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }

        if (appointment.getStatus() == AppointmentStatus.FINISHED) {
            return;
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("当前状态不可完成");
        }

        appointment.setStatus(AppointmentStatus.FINISHED);
        appointment.setUpdatedAt(LocalDateTime.now());
        updateById(appointment);
    }

    // ==========================
    // 完成 + 病例
    // ==========================
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void finishAppointmentWithMedicalRecord(MedicalRecord record) {
        medicalRecordService.save(record);
        finishAppointment(record.getAppointmentId());
    }

    // ==========================
    // 取消预约
    // ==========================
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = getById(appointmentId);

        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return;
        }

        if (appointment.getStatus() == AppointmentStatus.FINISHED) {
            throw new BusinessException("已完成预约不能取消");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setUpdatedAt(LocalDateTime.now());
        updateById(appointment);
    }

    /**
     * 根据医生 + 时间查询预约（时间冲突校验）
     */
    @Override
    public Appointment getByDoctorAndTime(Long doctorId, LocalDateTime time) {
        return this.getOne(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getDoctorId, doctorId)
                        .eq(Appointment::getAppointmentTime, time)
                        .eq(Appointment::getIsDeleted, 0)
                        .last("limit 1")
        );
    }

    /**
     * 超时未支付订单失效
     */
    @Override
    public void expireUnpaid() {
        baseMapper.expireUnpaid();
    }

    @Override
    public List<Map<String, Object>> getOwnerSchedule(String startDate, String endDate, String doctorName) {
        LocalDate today = LocalDate.now();

        // 默认查看未来7天
        LocalDate queryStart = (startDate == null || startDate.trim().isEmpty())
                ? today
                : LocalDate.parse(startDate);

        LocalDate queryEnd = (endDate == null || endDate.trim().isEmpty())
                ? queryStart.plusDays(6)
                : LocalDate.parse(endDate);

        // 保护：只允许查 7 天内，避免一次查太多
        if (queryEnd.isBefore(queryStart)) {
            throw new BusinessException("结束日期不能早于开始日期");
        }
        if (Duration.between(queryStart.atStartOfDay(), queryEnd.plusDays(1).atStartOfDay()).toDays() > 7) {
            throw new BusinessException("最多只能查询7天内的排班");
        }

        List<SysUser> doctorList = sysUserService.listByRoleCode("DOCTOR");
        if (doctorName != null && !doctorName.trim().isEmpty()) {
            String keyword = doctorName.trim();
            doctorList = doctorList.stream()
                    .filter(d -> d.getRealName() != null && d.getRealName().contains(keyword))
                    .toList();
        }
        if (doctorList == null || doctorList.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, SysUser> doctorMap = doctorList.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(SysUser::getId, d -> d, (a, b) -> a));

        Set<Long> doctorIds = doctorMap.keySet();
        if (doctorIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 只查日期范围内的排班
        List<DoctorSchedule> schedules = scheduleMapper.selectList(
                new LambdaQueryWrapper<DoctorSchedule>()
                        .in(DoctorSchedule::getDoctorId, doctorIds)
                        .ge(DoctorSchedule::getWorkDate, queryStart)
                        .le(DoctorSchedule::getWorkDate, queryEnd)
                        .orderByAsc(DoctorSchedule::getWorkDate)
                        .orderByAsc(DoctorSchedule::getStartTime)
        );

        if (schedules == null || schedules.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. 查询该日期范围内的预约记录
        LocalDateTime appointmentStart = queryStart.atStartOfDay();
        LocalDateTime appointmentEnd = queryEnd.plusDays(1).atStartOfDay();

        List<Appointment> appointments = appointmentMapper.selectList(
                new LambdaQueryWrapper<Appointment>()
                        .in(Appointment::getDoctorId, doctorIds)
                        .ge(Appointment::getAppointmentTime, appointmentStart)
                        .lt(Appointment::getAppointmentTime, appointmentEnd)
                        .eq(Appointment::getIsDeleted, 0)
                        .notIn(Appointment::getStatus, AppointmentStatus.CANCELLED, AppointmentStatus.EXPIRED)
        );

        // 4. 按 医生ID + 预约时间 统计已占用数量
        Map<String, Long> bookedCountMap = appointments.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getDoctorId() + "_" + a.getAppointmentTime(),
                        Collectors.counting()
                ));

        List<Map<String, Object>> result = new ArrayList<>();

        for (DoctorSchedule s : schedules) {
            LocalTime start = s.getStartTime();
            LocalTime end = s.getEndTime();

            long totalMinutes = Duration.between(start, end).toMinutes();
            int totalSlots = (int) (totalMinutes / 30);
            if (totalSlots <= 0) {
                continue;
            }

            int perSlotCapacity = Math.max(1, s.getCapacity() / totalSlots);

            Map<String, Object> map = new HashMap<>();
            map.put("workDate", s.getWorkDate());
            map.put("doctorId", s.getDoctorId());

            SysUser doctor = doctorMap.get(s.getDoctorId());
            map.put("doctorName", doctor == null ? "" : doctor.getRealName());

            List<Map<String, Object>> slots = new ArrayList<>();

            LocalTime slotStart = start;
            while (slotStart.isBefore(end)) {
                LocalDateTime dt = LocalDateTime.of(s.getWorkDate(), slotStart);
                String key = s.getDoctorId() + "_" + dt;
                int booked = bookedCountMap.getOrDefault(key, 0L).intValue();
                int remaining = Math.max(perSlotCapacity - booked, 0);

                Map<String, Object> slot = new HashMap<>();
                slot.put("scheduleId", s.getId());
                slot.put("appointmentTime", dt.toString());
                slot.put("remainingCount", remaining);
                slot.put("fee", defaultFee);
                slot.put("available", remaining > 0);

                slots.add(slot);

                // 防御性保护，避免异常数据死撑内存
                if (slots.size() > 48) {
                    throw new BusinessException("排班时间段异常，请检查排班配置");
                }

                slotStart = slotStart.plusMinutes(30);
            }

            map.put("slots", slots);
            result.add(map);

            // 防御性保护
            if (result.size() > 500) {
                throw new BusinessException("排班结果过大，请缩小查询范围");
            }
        }

        return result;
    }

    @Override
    public IPage<AppointmentPageVO> ownerPageList(long current, long size, Long ownerId) {
        Page<AppointmentPageVO> page = new Page<>(current, size);
        return baseMapper.selectOwnerPage(page, ownerId);
    }

    private BigDecimal resolveFee(BigDecimal fee) {
        return fee != null ? fee : defaultFee;
    }
}