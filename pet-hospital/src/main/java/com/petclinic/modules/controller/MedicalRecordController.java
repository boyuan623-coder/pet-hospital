package com.petclinic.modules.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petclinic.common.exception.BusinessException;
import com.petclinic.common.result.Result;
import com.petclinic.modules.config.security.AuthorizationHelper;
import com.petclinic.modules.config.security.LoginUser;
import com.petclinic.modules.config.security.SecurityUtils;
import com.petclinic.modules.entity.Appointment;
import com.petclinic.modules.entity.MedicalRecord;
import com.petclinic.modules.entity.Pet;
import com.petclinic.modules.service.IAppointmentService;
import com.petclinic.modules.service.IMedicalRecordService;
import com.petclinic.modules.service.IPetService;
import com.petclinic.modules.vo.MedicalRecordOwnerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/medical-record")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final IMedicalRecordService medicalRecordService;
    private final IAppointmentService appointmentService;
    private final IPetService petService;

    @GetMapping("/{id}")
    public Result<MedicalRecord> getById(@PathVariable Long id) {
        MedicalRecord record = medicalRecordService.getById(id);
        if (record == null) {
            throw new BusinessException("病例不存在");
        }
        assertCanAccessRecord(record);
        return Result.success(record);
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public Result<Void> update(@RequestBody MedicalRecord record) {
        if (record.getAppointmentId() == null) {
            MedicalRecord db = medicalRecordService.getById(record.getId());
            if (db == null) {
                throw new BusinessException("病例不存在");
            }
            record.setAppointmentId(db.getAppointmentId());
        }

        Appointment appointment = appointmentService.getById(record.getAppointmentId());
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (!AuthorizationHelper.isAdmin(loginUser)
                && !(AuthorizationHelper.isDoctor(loginUser)
                && appointment != null
                && appointment.getDoctorId().equals(loginUser.getUserId()))) {
            throw new BusinessException("无权修改该病例");
        }

        record.setUpdatedAt(java.time.LocalDateTime.now());
        medicalRecordService.updateById(record);
        return Result.success();
    }

    @PostMapping("/finish/{appointmentId}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public Result<Void> finish(@PathVariable Long appointmentId) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Appointment appointment = appointmentService.getById(appointmentId);
        AuthorizationHelper.assertCanComplete(appointment, loginUser);
        appointmentService.finishAppointment(appointmentId);
        return Result.success();
    }

    @GetMapping("/history")
    public Result<?> getHistoryByPet(@RequestParam Long petId) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Pet pet = petService.getById(petId);
        AuthorizationHelper.assertPetReadable(pet, loginUser);
        return Result.success(medicalRecordService.getHistoryByPet(petId, loginUser));
    }

    @GetMapping("/appointment/{appointmentId}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public Result<MedicalRecord> getOrCreateByAppointment(@PathVariable Long appointmentId) {
        Appointment appointment = appointmentService.getById(appointmentId);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }

        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (!AuthorizationHelper.isAdmin(loginUser)
                && !appointment.getDoctorId().equals(loginUser.getUserId())) {
            throw new BusinessException("无权访问该预约病例");
        }

        return Result.success(medicalRecordService.getOrCreateByAppointment(appointmentId));
    }

    @GetMapping("/owner/page")
    @PreAuthorize("hasRole('OWNER')")
    public Result<IPage<MedicalRecordOwnerVO>> ownerPage(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {

        Long ownerId = SecurityUtils.getLoginUser().getUserId();
        return Result.success(medicalRecordService.ownerPageList(current, size, ownerId));
    }

    private void assertCanAccessRecord(MedicalRecord record) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (AuthorizationHelper.isAdmin(loginUser) || AuthorizationHelper.isDoctor(loginUser)) {
            return;
        }
        if (AuthorizationHelper.isOwner(loginUser)) {
            Pet pet = petService.getById(record.getPetId());
            AuthorizationHelper.assertPetReadable(pet, loginUser);
            return;
        }
        throw new BusinessException("无权查看该病例");
    }
}
