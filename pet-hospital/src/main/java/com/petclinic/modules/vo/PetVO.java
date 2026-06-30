package com.petclinic.modules.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PetVO {
    private Long id;
    private String name;
    private String species;
    private String breed;
    private Long ownerId;
    private Integer gender;
    private LocalDate birthday;
    private String ownerName; // ⭐ 新增
}
