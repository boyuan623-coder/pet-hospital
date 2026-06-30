package com.petclinic.modules.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petclinic.common.result.Result;
import com.petclinic.modules.config.common.AppointmentStatus;
import com.petclinic.modules.config.security.AuthorizationHelper;
import com.petclinic.modules.config.security.LoginUser;
import com.petclinic.modules.config.security.SecurityUtils;
import com.petclinic.modules.entity.Appointment;
import com.petclinic.modules.entity.MedicalRecord;
import com.petclinic.modules.service.IAppointmentService;
import com.petclinic.modules.vo.AppointmentPageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointment")
@RequiredArgsConstructor
public class AppointmentController {

    private final IAppointmentService appointmentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','NURSE')")
    public Result<Void> create(@RequestBody Appointment appointment) {
        appointmentService.createWithValidate(appointment);
        return Result.success();
    }

    @PostMapping("/reserve")
    @PreAuthorize("hasRole('OWNER')")
    public Result<Long> reserve(@RequestBody Appointment appointment) {
        Long id = appointmentService.reserve(appointment);
        return Result.success(id);
    }

    @PostMapping("/pay/{id}")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public Result<Void> pay(@PathVariable Long id) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Appointment appointment = appointmentService.getById(id);
        AuthorizationHelper.assertCanPay(appointment, loginUser);
        appointmentService.pay(id);
        return Result.success();
    }

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN','NURSE')")
    public Result<IPage<AppointmentPageVO>> page(
            @RequestParam long current,
            @RequestParam long size,
            @RequestParam(required = false) String petName
    ) {
        LoginUser loginUser = SecurityUtils.getLoginUser();

        Long doctorId = null;
        if (AuthorizationHelper.isDoctor(loginUser)) {
            doctorId = loginUser.getUser().getId();
        }

        return Result.success(
                appointmentService.pageList(current, size, doctorId, petName)
        );
    }

    @PostMapping("/complete/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public Result<Void> complete(@PathVariable Long id) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Appointment appointment = appointmentService.getById(id);
        AuthorizationHelper.assertCanComplete(appointment, loginUser);
        appointmentService.finishAppointment(id);
        return Result.success();
    }

    @PostMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Appointment appointment = appointmentService.getById(id);
        AuthorizationHelper.assertCanCancel(appointment, loginUser);
        appointmentService.cancelAppointment(id);
        return Result.success();
    }

    @PostMapping("/completeWithRecord")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public Result<Void> completeWithRecord(@RequestBody MedicalRecord record) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Appointment appointment = appointmentService.getById(record.getAppointmentId());
        AuthorizationHelper.assertCanComplete(appointment, loginUser);
        appointmentService.finishAppointmentWithMedicalRecord(record);
        return Result.success();
    }

    @PostMapping("/confirm/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> confirm(@PathVariable Long id) {
        Appointment appointment = appointmentService.getById(id);
        if (appointment == null) {
            return Result.error("预约不存在");
        }

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            return Result.error("当前状态不可确认");
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setUpdatedAt(java.time.LocalDateTime.now());
        appointmentService.updateById(appointment);

        return Result.success();
    }

    @GetMapping("/owner/schedule")
    public Result<List<Map<String, Object>>> ownerSchedule(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) String doctorName
    ) {
        return Result.success(appointmentService.getOwnerSchedule(startDate, endDate, doctorName));
    }

    @GetMapping("/owner/page")
    @PreAuthorize("hasRole('OWNER')")
    public Result<IPage<AppointmentPageVO>> ownerPage(
            @RequestParam long current,
            @RequestParam long size
    ) {
        Long ownerId = SecurityUtils.getLoginUser().getUser().getId();
        return Result.success(appointmentService.ownerPageList(current, size, ownerId));
    }
}
