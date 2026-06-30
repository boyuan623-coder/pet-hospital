package com.petclinic.modules.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petclinic.common.exception.BusinessException;
import com.petclinic.modules.config.common.AppointmentStatus;
import com.petclinic.modules.config.common.DoctorWorkStatus;
import com.petclinic.modules.entity.Appointment;
import com.petclinic.modules.entity.DoctorSchedule;
import com.petclinic.modules.entity.DoctorStatus;
import com.petclinic.modules.mapper.AppointmentMapper;
import com.petclinic.modules.mapper.DoctorScheduleMapper;
import com.petclinic.modules.service.IDoctorScheduleService;
import com.petclinic.modules.service.IDoctorStatusService;
import com.petclinic.modules.vo.DayScheduleVO;
import com.petclinic.modules.vo.TimeSlotVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DoctorScheduleServiceImpl
        extends ServiceImpl<DoctorScheduleMapper, DoctorSchedule>
        implements IDoctorScheduleService {

    private final AppointmentMapper appointmentMapper;
    private final IDoctorStatusService doctorStatusService;

    /**
     * 护士 / 用户 查询医生未来排班
     */
    @Override
    public List<DoctorSchedule> listAvailableByDoctor(Long doctorId) {

        LocalDate today = LocalDate.now();

        return list(new LambdaQueryWrapper<DoctorSchedule>()
                .eq(DoctorSchedule::getDoctorId, doctorId)
                .ge(DoctorSchedule::getWorkDate, today)
                .orderByAsc(DoctorSchedule::getWorkDate)
                .orderByAsc(DoctorSchedule::getStartTime));
    }

    /**
     * 医生查看自己一周排班
     */
    @Override
    public List<DayScheduleVO> getMyWeekSchedule(Long doctorId) {

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(6);

        List<DoctorSchedule> schedules = list(new LambdaQueryWrapper<DoctorSchedule>()
                .eq(DoctorSchedule::getDoctorId, doctorId)
                .between(DoctorSchedule::getWorkDate, start, end)
                .orderByAsc(DoctorSchedule::getWorkDate)
                .orderByAsc(DoctorSchedule::getStartTime));

        Map<LocalDate, List<DoctorSchedule>> map = new LinkedHashMap<>();

        for (DoctorSchedule s : schedules) {
            map.computeIfAbsent(s.getWorkDate(), k -> new ArrayList<>()).add(s);
        }

        List<DayScheduleVO> result = new ArrayList<>();

        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            result.add(buildDaySlots(doctorId, d, map.getOrDefault(d, Collections.emptyList())));
        }

        return result;
    }

    /**
     * 护士根据医生+日期查询某天排班（核心）
     */
    @Override
    public DayScheduleVO getDoctorDaySchedule(Long doctorId, LocalDate date) {

        List<DoctorSchedule> schedules = list(
                new LambdaQueryWrapper<DoctorSchedule>()
                        .eq(DoctorSchedule::getDoctorId, doctorId)
                        .eq(DoctorSchedule::getWorkDate, date)
                        .orderByAsc(DoctorSchedule::getStartTime)
        );

        return buildDaySlots(doctorId, date, schedules);
    }

    /**
     * 保存排班
     */
    @Transactional
    @Override
    public void saveSchedule(DoctorSchedule schedule) {

        if (schedule.getStartTime() == null ||
                schedule.getEndTime() == null ||
                !schedule.getStartTime().isBefore(schedule.getEndTime())) {
            throw new BusinessException("排班时间不合法");
        }

        if (schedule.getCapacity() == null || schedule.getCapacity() <= 0) {
            throw new BusinessException("capacity 必须 > 0");
        }

        saveOrUpdate(schedule);
    }

    @Transactional
    @Override
    public void removeSchedule(Long id) {
        removeById(id);
    }

    // ======================================================
    // 🔥 核心优化区（无 N+1 查询）
    // ======================================================

    private DayScheduleVO buildDaySlots(Long doctorId,
                                        LocalDate date,
                                        List<DoctorSchedule> daySchedules) {

        DayScheduleVO day = new DayScheduleVO();
        day.setDate(date);

        if (daySchedules == null || daySchedules.isEmpty()) {
            day.setSlots(Collections.emptyList());
            return day;
        }

        DoctorStatus status = doctorStatusService.getOrInit(doctorId);
        boolean isBusy = DoctorWorkStatus.BUSY.name().equals(status.getStatus());

        // 🔥 一次性查询当天预约
        Map<LocalTime, Long> bookedMap = getBookedMap(doctorId, date);

        List<TimeSlotVO> slots = new ArrayList<>();

        for (DoctorSchedule schedule : daySchedules) {
            slots.addAll(generateSlotsForSchedule(schedule, bookedMap, isBusy));
        }

        slots.sort(Comparator.comparing(TimeSlotVO::getTime));

        day.setSlots(slots);
        return day;
    }

    /**
     * 🔥 一次性查询当天预约
     */
    private Map<LocalTime, Long> getBookedMap(Long doctorId, LocalDate date) {

        List<Appointment> list = appointmentMapper.selectList(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getDoctorId, doctorId)
                        .between(
                                Appointment::getAppointmentTime,
                                date.atStartOfDay(),
                                date.atTime(23, 59, 59)
                        )
                        .notIn(Appointment::getStatus,
                                AppointmentStatus.CANCELLED,
                                AppointmentStatus.EXPIRED)
        );

        Map<LocalTime, Long> map = new HashMap<>();

        for (Appointment a : list) {

            LocalTime time = a.getAppointmentTime()
                    .toLocalTime()
                    .withSecond(0)
                    .withNano(0);

            map.put(time, map.getOrDefault(time, 0L) + 1);
        }

        return map;
    }


    /**
     * 生成某一段排班的 30min slot
     */
    private List<TimeSlotVO> generateSlotsForSchedule(
            DoctorSchedule schedule,
            Map<LocalTime, Long> bookedMap,
            boolean isBusy) {

        List<TimeSlotVO> list = new ArrayList<>();

        LocalTime start = schedule.getStartTime().withSecond(0).withNano(0);
        LocalTime end   = schedule.getEndTime().withSecond(0).withNano(0);

        int totalMinutes = (int) Duration.between(start, end).toMinutes();

        if (totalMinutes < 30 || totalMinutes > 24 * 60) {
            throw new BusinessException("排班时间异常");
        }

        int slotCount = totalMinutes / 30;

        int totalCapacity = schedule.getCapacity();
        int baseCapacity = totalCapacity / slotCount;
        int remainder = totalCapacity % slotCount;

        LocalTime t = start;

        for (int i = 0; i < slotCount; i++) {

            TimeSlotVO vo = new TimeSlotVO();
            vo.setTime(t);

            int slotCapacity = baseCapacity;

            // 前 remainder 个 slot 多 1
            if (i < remainder) {
                slotCapacity++;
            }

            if (isBusy) {
                vo.setStatus("BUSY");
                vo.setRemaining(0);
            } else {

                long booked = bookedMap.getOrDefault(t, 0L);
                int remaining = slotCapacity - (int) booked;

                vo.setRemaining(Math.max(0, remaining));
                vo.setStatus(remaining <= 0 ? "FULL" : "FREE");
            }

            list.add(vo);
            t = t.plusMinutes(30);
        }

        return list;
    }

}
