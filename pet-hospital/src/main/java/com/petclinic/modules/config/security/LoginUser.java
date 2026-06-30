package com.petclinic.modules.config.security;

import com.petclinic.modules.entity.SysUser;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 登录用户信息封装类
 * 实现 Spring Security 的 UserDetails 接口，用于认证和授权流程
 * 包装 SysUser 实体，提供用户基本信息和权限列表
 */
@Data
@AllArgsConstructor
public class LoginUser implements UserDetails {

    private SysUser user;

    /** 权限缓存（后续可从角色表查） */
    private List<GrantedAuthority> authorities;

    /** 构造器：当前阶段默认 ROLE_USER */
    public LoginUser(SysUser user) {
        this.user = user;
        this.authorities = List.of(
                new SimpleGrantedAuthority("ROLE_USER")
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword(); // BCrypt
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    /** 账号是否过期 */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /** 账号是否锁定（可扩展） */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /** 凭证是否过期 */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /** 是否启用：映射业务 status */
    @Override
    public boolean isEnabled() {
        return user.getStatus() != null && user.getStatus() == 1;
    }

    public Long getUserId() {
        return user.getId();
    }

    public String getRealName() {
        return user.getRealName();
    }

}
