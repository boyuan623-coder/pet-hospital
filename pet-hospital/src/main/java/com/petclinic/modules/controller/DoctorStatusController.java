package com.petclinic.modules.controller;

import com.petclinic.common.result.Result;
import com.petclinic.modules.config.security.SecurityUtils;
import com.petclinic.modules.entity.DoctorStatus;
import com.petclinic.modules.service.IDoctorStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctor/status")
@RequiredArgsConstructor
public class DoctorStatusController {

    private final IDoctorStatusService statusService;

    @PostMapping("/busy")
    @PreAuthorize("hasRole('DOCTOR')")
    public Result<Void> busy() {
        Long doctorId = SecurityUtils.getLoginUser().getUser().getId();
        statusService.setBusy(doctorId);
        return Result.success();
    }

    @PostMapping("/free")
    @PreAuthorize("hasRole('DOCTOR')")
    public Result<Void> free() {
        Long doctorId = SecurityUtils.getLoginUser().getUser().getId();
        statusService.setFree(doctorId);
        return Result.success();
    }

    @GetMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public Result<DoctorStatus> me() {
        Long doctorId = SecurityUtils.getLoginUser().getUser().getId();
        return Result.success(statusService.getOrInit(doctorId));
    }
}
