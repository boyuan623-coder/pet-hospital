package com.petclinic.modules.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PrescriptionItemVO {

    private Long id;
    private Long prescriptionId;
    private Long drugId;

    private String drugName;   // ⭐ 关键

    private Integer quantity;
    private BigDecimal unitPrice;
    private String usageNote;
}