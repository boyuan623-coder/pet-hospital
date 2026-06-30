package com.petclinic.modules.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DrugVO {
    private Long id;
    private String name;
    private String spec;
    private String unit;
    private BigDecimal price;

    private Integer warningThreshold;
    private Integer status;

    private Integer quantity; // 来自 drug_stock.quantity

    private Boolean lowStock; // quantity <= warningThreshold

    private LocalDateTime createdAt;
}