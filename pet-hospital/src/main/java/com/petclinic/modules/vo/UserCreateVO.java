package com.petclinic.modules.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserCreateVO {

    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private Integer status;
    private List<Long> roleIds;
}
