package com.petclinic.modules.controller;

import com.petclinic.common.result.Result;
import com.petclinic.modules.form.LoginForm;
import com.petclinic.modules.entity.SysUser;
import com.petclinic.modules.config.security.JwtUtils;
import com.petclinic.modules.service.ISysUserService;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final ISysUserService sysUserService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginForm request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtUtils.generateToken(request.getUsername());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);

        return Result.success(data);
    }

    @GetMapping("/info")
    public Result<? extends Object> info(Authentication authentication) {
        String username = authentication.getName();

        SysUser user = sysUserService.lambdaQuery()
                .eq(SysUser::getUsername, username)
                .one();

        if (user == null) {
            return Result.<Map<String, Object>>error("用户不存在");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("name", user.getRealName());
        data.put("username", user.getUsername());
        List<String> roles = sysUserService.getRoleCodesByUserId(user.getId());
        data.put("roles", roles.stream().map(String::toLowerCase).toList());
        data.put("avatar", "");

        return Result.success(data);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterRequest request) {
        SysUser exist = sysUserService.lambdaQuery()
                .eq(SysUser::getUsername, request.getUsername())
                .eq(SysUser::getIsDeleted, 0)
                .one();

        if (exist != null) {
            return Result.error("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(sysUserService.getPasswordEncoder().encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setStatus(1);
        user.setIsDeleted(0);

        sysUserService.save(user);
        sysUserService.bindOwnerRole(user.getId());

        return Result.success();
    }

    @Data
    static class RegisterRequest {
        private String username;
        private String password;
        private String email;
    }
}
