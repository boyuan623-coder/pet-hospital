package com.petclinic.modules.vo;

import lombok.Data;

@Data
public class PetSearchVO {
    private Long id;
    private String name;
    private Long ownerId;
    private String ownerName;
}
