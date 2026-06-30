package com.petclinic.modules.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DrugCreateDTO {
    private String name;
    private String spec;
    private String unit;
    private BigDecimal price;
    private Integer warningThreshold;
    private Integer status;   // 可选：默认启用
    private Integer initStock; // 可选：护士/管理员新增时可设置初始库存
}
