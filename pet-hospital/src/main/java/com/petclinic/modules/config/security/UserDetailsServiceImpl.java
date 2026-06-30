package com.petclinic.modules.config.security;


import com.petclinic.modules.entity.SysRole;
import com.petclinic.modules.entity.SysUser;
import com.petclinic.modules.entity.SysUserRole;
import com.petclinic.modules.service.ISysRoleService;
import com.petclinic.modules.service.ISysUserRoleService;
import com.petclinic.modules.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户详情服务实现类
 * 实现 Spring Security 的 UserDetailsService 接口
 * 负责从数据库加载用户信息和权限，用于认证流程
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final ISysUserService sysUserService;
    private final ISysUserRoleService sysUserRoleService;
    private final ISysRoleService sysRoleService;

    /**
     * 根据用户名加载用户详情
     *
     * @param username 用户名
     * @return UserDetails 包含用户信息和权限的详情对象
     * @throws UsernameNotFoundException 当用户不存在时抛出
     * @throws DisabledException 当用户账号被禁用时抛出
     *
     * 加载流程：
     * 1. 根据用户名查询未删除的用户记录
     * 2. 校验用户状态，禁用的账号抛出异常
     * 3. 查询用户关联的所有角色
     * 4. 将角色转换为 Spring Security 的权限格式（ROLE_前缀）
     * 5. 如果没有分配任何角色，默认赋予 ROLE_USER 角色
     * 6. 返回封装了用户信息和权限的 LoginUser 对象
     */
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // 1. 查询用户
        SysUser user = sysUserService.lambdaQuery()
                .eq(SysUser::getUsername, username)
                .eq(SysUser::getIsDeleted, 0)
                .one();

        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }

        // 2. 状态校验
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new DisabledException("账号已被禁用");
        }

        // 3. 查询用户角色
        List<SysUserRole> userRoles = sysUserRoleService.lambdaQuery()
                .eq(SysUserRole::getUserId, user.getId())
                .list();

        // 4. 组装权限
        List<GrantedAuthority> authorities = new ArrayList<>();

        for (SysUserRole ur : userRoles) {
            SysRole role = sysRoleService.getById(ur.getRoleId());
            if (role != null) {
                authorities.add(
                        new SimpleGrantedAuthority("ROLE_" + role.getCode())
                );
            }
        }

        // 5. 兜底角色
        if (authorities.isEmpty()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }

        return new LoginUser(user, authorities);
    }
}
