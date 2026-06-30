package com.petclinic.modules.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petclinic.common.exception.BusinessException;
import com.petclinic.modules.entity.SysRole;
import com.petclinic.modules.entity.SysUser;
import com.petclinic.modules.entity.SysUserRole;
import com.petclinic.modules.mapper.SysRoleMapper;
import com.petclinic.modules.mapper.SysUserMapper;
import com.petclinic.modules.mapper.SysUserRoleMapper;
import com.petclinic.modules.service.ISysUserService;
import com.petclinic.modules.vo.UserCreateVO;
import com.petclinic.modules.vo.UserUpdateVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl
        extends ServiceImpl<SysUserMapper, SysUser>
        implements ISysUserService {

    private final PasswordEncoder passwordEncoder;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;

    @Override
    public boolean save(SysUser user) {
        encodePasswordIfNeeded(user, user.getPassword());
        return super.save(user);
    }

    @Override
    public Page<SysUser> pageUser(Long pageNum, Long pageSize, String username, String roleCode) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getIsDeleted, 0);

        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }

        if (StringUtils.hasText(roleCode)) {
            List<Long> userIds = getUserIdsByRoleCode(roleCode);
            if (userIds.isEmpty()) {
                page.setRecords(Collections.emptyList());
                page.setTotal(0);
                return page;
            }
            wrapper.in(SysUser::getId, userIds);
        }

        page = this.page(page, wrapper);
        page.getRecords().forEach(this::fillRoleInfo);
        return page;
    }

    @Override
    public boolean deleteBatch(List<Long> ids) {
        return this.removeBatchByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserWithRoles(UserUpdateVO vo) {
        SysUser user = new SysUser();
        user.setId(vo.getId());
        user.setRealName(vo.getRealName());
        user.setPhone(vo.getPhone());
        user.setEmail(vo.getEmail());
        user.setStatus(vo.getStatus());
        this.updateById(user);

        userRoleMapper.delete(
                new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, vo.getId())
        );

        bindRoles(vo.getId(), vo.getRoleIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveUserWithRoles(UserCreateVO vo) {
        if (!StringUtils.hasText(vo.getUsername())) {
            throw new BusinessException("用户名不能为空");
        }

        long count = this.lambdaQuery()
                .eq(SysUser::getUsername, vo.getUsername())
                .eq(SysUser::getIsDeleted, 0)
                .count();
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(vo.getUsername());
        user.setRealName(vo.getRealName());
        user.setPhone(vo.getPhone());
        user.setEmail(vo.getEmail());
        user.setStatus(vo.getStatus() == null ? 1 : vo.getStatus());
        user.setIsDeleted(0);

        String rawPassword = StringUtils.hasText(vo.getPassword()) ? vo.getPassword() : "123456";
        user.setPassword(passwordEncoder.encode(rawPassword));
        this.save(user);

        bindRoles(user.getId(), vo.getRoleIds());
    }

    @Override
    public void bindOwnerRole(Long userId) {
        SysRole role = roleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getCode, "OWNER")
                        .eq(SysRole::getIsDeleted, 0)
        );

        if (role == null) {
            throw new BusinessException("OWNER 角色不存在");
        }

        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(role.getId());
        userRoleMapper.insert(userRole);
    }

    @Override
    public PasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }

    @Override
    public List<String> getRoleCodesByUserId(Long userId) {
        return roleMapper.selectRoleCodesByUserId(userId);
    }

    @Override
    public List<SysUser> listByRoleCode(String roleCode) {
        List<Long> userIds = getUserIdsByRoleCode(roleCode);
        if (userIds.isEmpty()) {
            return Collections.emptyList();
        }
        return this.listByIds(userIds);
    }

    private List<Long> getUserIdsByRoleCode(String roleCode) {
        SysRole role = roleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getCode, roleCode)
                        .eq(SysRole::getIsDeleted, 0)
        );
        if (role == null) {
            return Collections.emptyList();
        }

        return userRoleMapper.selectList(
                        new LambdaQueryWrapper<SysUserRole>()
                                .eq(SysUserRole::getRoleId, role.getId())
                ).stream()
                .map(SysUserRole::getUserId)
                .collect(Collectors.toList());
    }

    private void bindRoles(Long userId, List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        for (Long roleId : roleIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleMapper.insert(ur);
        }
    }

    private void fillRoleInfo(SysUser user) {
        List<SysUserRole> relations = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, user.getId())
        );

        if (relations.isEmpty()) {
            return;
        }

        List<Long> roleIds = relations.stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());
        user.setRoleIds(roleIds);

        SysRole role = roleMapper.selectById(roleIds.get(0));
        if (role != null) {
            user.setRoleName(role.getName());
        }
    }

    private void encodePasswordIfNeeded(SysUser user, String rawPassword) {
        if (!StringUtils.hasText(rawPassword)) {
            user.setPassword(passwordEncoder.encode("123456"));
            return;
        }
        if (rawPassword.startsWith("$2a$") || rawPassword.startsWith("$2b$")) {
            user.setPassword(rawPassword);
            return;
        }
        user.setPassword(passwordEncoder.encode(rawPassword));
    }
}
