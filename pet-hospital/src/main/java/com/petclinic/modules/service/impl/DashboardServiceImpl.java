package com.petclinic.modules.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.petclinic.modules.config.common.AppointmentStatus;
import com.petclinic.modules.config.common.PrescriptionStatus;
import com.petclinic.modules.entity.*;
import com.petclinic.modules.mapper.StatisticsMapper;
import com.petclinic.modules.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements IDashboardService {

    private final ISysUserService sysUserService;
    private final IPetService petService;
    private final IAppointmentService appointmentService;
    private final ISysRoleService sysRoleService;
    private final ISysUserRoleService sysUserRoleService;
    private final IPrescriptionService prescriptionService;
    private final StatisticsMapper statisticsMapper;

    /**
     * 获取首页统计数据
     *
     * @return Map<String, Object> 包含以下统计信息的 Map 对象：
     *         - userCount: 用户总数（排除已删除）
     *         - petCount: 宠物总数（排除已删除）
     *         - doctorCount: 医生总数（具有 DOCTOR 角色的用户数）
     *         - todayAppointment: 今日预约总数
     *         - pendingAppointment: 今日待处理预约数
     *         - confirmedAppointment: 今日已确认预约数
     *         - completedAppointment: 今日已完成预约数
     *         - cancelledAppointment: 今日已取消预约数
     */
    @Override
    public Map<String, Object> getHomeStat() {
        Map<String, Object> map = new HashMap<>();

        // 1. 用户总数
        long userCount = sysUserService.count(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getIsDeleted, 0)
        );

        // 2. 宠物总数
        long petCount = petService.count(
                new LambdaQueryWrapper<Pet>()
                        .eq(Pet::getIsDeleted, 0)
        );

        // 3. 今日预约统计
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.atTime(23, 59, 59);

        long todayAppointment = appointmentService.count(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getIsDeleted, 0)
                        .between(Appointment::getAppointmentTime, start, end)
        );

        long pendingAppointment = appointmentService.count(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getIsDeleted, 0)
                        .eq(Appointment::getStatus, AppointmentStatus.PENDING)
                        .between(Appointment::getAppointmentTime, start, end)
        );

        long confirmedAppointment = appointmentService.count(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getIsDeleted, 0)
                        .eq(Appointment::getStatus, AppointmentStatus.CONFIRMED)
                        .between(Appointment::getAppointmentTime, start, end)
        );

        long completedAppointment = appointmentService.count(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getIsDeleted, 0)
                        .eq(Appointment::getStatus, AppointmentStatus.FINISHED) // ✅ 改这里
                        .between(Appointment::getAppointmentTime, start, end)
        );

        long cancelledAppointment = appointmentService.count(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getIsDeleted, 0)
                        .eq(Appointment::getStatus, AppointmentStatus.CANCELLED)
                        .between(Appointment::getAppointmentTime, start, end)
        );

        // 4. 医生数量
        long doctorCount = countDoctor();

        long pendingPrescription = prescriptionService.count(
                new LambdaQueryWrapper<Prescription>()
                        .eq(Prescription::getIsDeleted, 0)
                        .eq(Prescription::getStatus, PrescriptionStatus.PENDING)
        );

        String startStr = start.toString().replace('T', ' ');
        String endStr = end.toString().replace('T', ' ');

        var appointmentIncome = statisticsMapper.sumAppointmentIncomeToday(startStr, endStr);
        var drugIncome = statisticsMapper.sumDrugIncomeToday(startStr, endStr);
        var totalIncome = appointmentIncome.add(drugIncome);

        map.put("userCount", userCount);
        map.put("petCount", petCount);
        map.put("todayAppointment", todayAppointment);
        map.put("doctorCount", doctorCount);

        map.put("pendingAppointment", pendingAppointment);
        map.put("confirmedAppointment", confirmedAppointment);
        map.put("completedAppointment", completedAppointment);
        map.put("cancelledAppointment", cancelledAppointment);
        map.put("pendingPrescription", pendingPrescription);
        map.put("todayAppointmentIncome", appointmentIncome);
        map.put("todayDrugIncome", drugIncome);
        map.put("todayTotalIncome", totalIncome);

        return map;
    }

    /**
     * 统计医生数量
     */
    private long countDoctor() {
        SysRole role = sysRoleService.getOne(
                new LambdaQueryWrapper<SysRole>()
                        .in(SysRole::getCode, "doctor", "DOCTOR")
                        .last("limit 1")
        );

        if (role == null) {
            return 0L;
        }

        List<SysUserRole> list = sysUserRoleService.list(
                new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getRoleId, role.getId())
        );

        if (list == null || list.isEmpty()) {
            return 0L;
        }

        List<Long> userIds = list.stream()
                .map(SysUserRole::getUserId)
                .distinct()
                .collect(Collectors.toList());

        if (userIds.isEmpty()) {
            return 0L;
        }

        return sysUserService.count(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getIsDeleted, 0)
                        .in(SysUser::getId, userIds)
        );
    }
}