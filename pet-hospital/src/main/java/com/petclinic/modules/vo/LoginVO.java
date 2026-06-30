package com.petclinic.modules.vo;

import lombok.Data;

import java.util.List;

@Data
public class LoginVO {

    private String token;
    private String name;
    private List<String> roles;

}
