package com.petclinic.modules.vo;

import com.petclinic.modules.config.common.InvoiceStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InvoicePageVO {

    private Long id;
    private String invoiceNo;
    private Long prescriptionId;
    private BigDecimal totalAmount;
    private String payMethod;
    private LocalDateTime payTime;
    private InvoiceStatus status;
    private LocalDateTime createdAt;

    private String petName;
    private String ownerName;
    private String doctorName;
}
