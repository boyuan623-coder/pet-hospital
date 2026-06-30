package com.petclinic.modules.dto;

import lombok.Data;

@Data
public class StockOutDTO {
    private Long drugId;
    private Integer qty;            // >0
    private Long prescriptionId;    // 处方ID（业务ID）
}
