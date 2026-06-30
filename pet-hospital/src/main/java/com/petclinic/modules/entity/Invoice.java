package com.petclinic.modules.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.petclinic.modules.config.common.InvoiceStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("invoice")
public class Invoice {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String invoiceNo;

    private Long prescriptionId;

    private Long ownerId;

    private Long petId;

    private BigDecimal totalAmount;

    private String payMethod;

    private LocalDateTime payTime;

    private Long operatorId;

    private InvoiceStatus status;

    private LocalDateTime createdAt;

    @TableLogic
    private Integer isDeleted;
}
