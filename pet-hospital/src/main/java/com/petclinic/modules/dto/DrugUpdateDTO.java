package com.petclinic.modules.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DrugUpdateDTO {
    private Long id;
    private String name;
    private String spec;
    private String unit;
    private BigDecimal price;
    private Integer warningThreshold;
}