package com.petclinic.modules.controller;

import com.petclinic.common.result.Result;
import com.petclinic.modules.entity.SysUser;
import com.petclinic.modules.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/owner")
@RequiredArgsConstructor
public class OwnerController {

    private final ISysUserService userService;

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN','NURSE','DOCTOR')")
    public Result<List<SysUser>> list() {
        return Result.success(userService.listByRoleCode("OWNER"));
    }
}
