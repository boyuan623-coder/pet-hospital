package com.petclinic.modules.dto;

import lombok.Data;

@Data
public class StockInDTO {
    private Long drugId;
    private Integer qty; // >0
}