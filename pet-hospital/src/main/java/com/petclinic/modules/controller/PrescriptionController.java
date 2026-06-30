package com.petclinic.modules.controller;

import com.petclinic.common.result.Result;
import com.petclinic.modules.config.security.SecurityUtils;
import com.petclinic.modules.dto.PrescriptionDto;
import com.petclinic.modules.entity.Prescription;
import com.petclinic.modules.entity.PrescriptionItem;
import com.petclinic.modules.service.IPrescriptionItemService;
import com.petclinic.modules.service.IPrescriptionService;
import com.petclinic.modules.vo.PageResult;
import com.petclinic.modules.vo.PrescriptionDetailVO;
import com.petclinic.modules.vo.PrescriptionPageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final IPrescriptionService prescriptionService;
    private final IPrescriptionItemService itemService;

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public Result<Void> create(@RequestBody PrescriptionDto form) {
        prescriptionService.createWithItems(
                form.getPrescription(),
                form.getItems()
        );
        return Result.success();
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('NURSE','ADMIN')")
    public Result<PageResult<PrescriptionPageVO>> pending(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return Result.success(
                prescriptionService.pageByStatus("PENDING", pageNum, pageSize)
        );
    }

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('NURSE','ADMIN')")
    public Result<PageResult<PrescriptionPageVO>> page(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return Result.success(
                prescriptionService.pageByStatus(status, pageNum, pageSize)
        );
    }

    @GetMapping("/medicalRecord/{medicalRecordId}")
    public Result<Prescription> getByMedicalRecordId(@PathVariable Long medicalRecordId) {
        Prescription prescription = prescriptionService.lambdaQuery()
                .eq(Prescription::getMedicalRecordId, medicalRecordId)
                .one();
        return Result.success(prescription);
    }

    @GetMapping("/{id}")
    public Result<Prescription> get(@PathVariable Long id) {
        return Result.success(prescriptionService.getById(id));
    }

    @PostMapping("/{id}/dispense")
    @PreAuthorize("hasAnyRole('NURSE','ADMIN')")
    public Result<Void> dispense(@PathVariable Long id) {
        Long nurseId = SecurityUtils.getLoginUser().getUser().getId();
        prescriptionService.dispense(id, nurseId);
        return Result.success();
    }

    @GetMapping("/{id}/items")
    public Result<List<PrescriptionItem>> items(@PathVariable Long id) {
        return Result.success(
                itemService.lambdaQuery()
                        .eq(PrescriptionItem::getPrescriptionId, id)
                        .list()
        );
    }

    @PostMapping("/{id}/items")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public Result<?> addItem(@PathVariable Long id,
                             @RequestBody PrescriptionItem item) {
        prescriptionService.addItem(id, item);
        return Result.success();
    }

    @GetMapping("/{id}/detail")
    public Result<PrescriptionDetailVO> detail(@PathVariable Long id) {
        return Result.success(prescriptionService.getDetail(id));
    }
}
