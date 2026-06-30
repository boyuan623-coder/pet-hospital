package com.petclinic.modules.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petclinic.common.result.Result;
import com.petclinic.modules.entity.SysRole;
import com.petclinic.modules.entity.SysUser;
import com.petclinic.modules.entity.SysUserRole;
import com.petclinic.modules.service.ISysRoleService;
import com.petclinic.modules.service.ISysUserRoleService;
import com.petclinic.modules.service.ISysUserService;
import com.petclinic.modules.vo.UserCreateVO;
import com.petclinic.modules.vo.UserUpdateVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/admin/user")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class UserController {

    private final ISysUserService userService;
    private final ISysRoleService roleService;
    private final ISysUserRoleService userRoleService;

    @GetMapping("/page")
    public Result<Page<SysUser>> page(
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role
    ) {
        return Result.success(userService.pageUser(pageNum, pageSize, username, role));
    }

    @PostMapping
    public Result<Void> add(@RequestBody UserCreateVO vo) {
        userService.saveUserWithRoles(vo);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody UserUpdateVO vo) {
        userService.updateUserWithRoles(vo);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success();
    }

    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        userService.removeBatchByIds(ids);
        return Result.success();
    }

    @GetMapping("/roles")
    public Result<List<SysRole>> roles() {
        return Result.success(roleService.list());
    }

    @GetMapping("/doctor/list")
    public Result<List<SysUser>> doctorList() {
        SysRole doctorRole = roleService.lambdaQuery()
                .eq(SysRole::getCode, "DOCTOR")
                .one();

        if (doctorRole == null) {
            return Result.success(Collections.emptyList());
        }

        List<Long> userIds = userRoleService.lambdaQuery()
                .eq(SysUserRole::getRoleId, doctorRole.getId())
                .list()
                .stream()
                .map(SysUserRole::getUserId)
                .toList();

        if (userIds.isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        return Result.success(userService.listByIds(userIds));
    }
}
