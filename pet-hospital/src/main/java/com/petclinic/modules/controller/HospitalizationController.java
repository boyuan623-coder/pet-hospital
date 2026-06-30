package com.petclinic.modules.controller;

import com.petclinic.common.result.Result;
import com.petclinic.modules.config.security.SecurityUtils;
import com.petclinic.modules.entity.Hospitalization;
import com.petclinic.modules.service.IHospitalizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hospitalization")
@PreAuthorize("hasAnyRole('NURSE','DOCTOR','ADMIN')")
@RequiredArgsConstructor
public class HospitalizationController {

    private final IHospitalizationService service;

    @GetMapping("/list")
    public Result<List<Hospitalization>> list() {
        return Result.success(service.list());
    }

    @PostMapping
    public Result<?> create(@RequestBody Hospitalization hospitalization) {
        hospitalization.setDoctorId(SecurityUtils.getLoginUser().getUser().getId());

        if (hospitalization.getStatus() == null) {
            hospitalization.setStatus("IN");
        }

        service.save(hospitalization);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Hospitalization hospitalization) {
        service.updateById(hospitalization);
        return Result.success();
    }

    @PutMapping("/{id}/discharge")
    public Result<?> discharge(@PathVariable Long id) {
        service.discharge(id);
        return Result.success();
    }
}
