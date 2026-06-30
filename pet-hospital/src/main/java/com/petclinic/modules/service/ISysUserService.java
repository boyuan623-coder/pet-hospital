package com.petclinic.modules.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petclinic.modules.entity.SysUser;
import com.petclinic.modules.vo.UserCreateVO;
import com.petclinic.modules.vo.UserUpdateVO;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

public interface ISysUserService extends IService<SysUser> {

    Page<SysUser> pageUser(Long pageNum, Long pageSize, String username, String roleCode);

    boolean deleteBatch(List<Long> ids);

    void updateUserWithRoles(UserUpdateVO vo);

    void saveUserWithRoles(UserCreateVO vo);

    void bindOwnerRole(Long userId);

    PasswordEncoder getPasswordEncoder();

    List<String> getRoleCodesByUserId(Long userId);

    List<SysUser> listByRoleCode(String roleCode);
}
