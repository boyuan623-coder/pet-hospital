package com.petclinic.modules.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DrugStockLogVO {
    private Long id;
    private Long drugId;
    private Integer changeQty;
    private String bizType;
    private Long bizId;
    private Long operatorId;
    private LocalDateTime createdAt;
}
