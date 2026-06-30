package com.petclinic.modules.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserUpdateVO {

    private Long id;
    private String realName;
    private String phone;
    private String email;
    private Integer status;

    // ⭐ 角色ID列表（重点）
    private List<Long> roleIds;
}
