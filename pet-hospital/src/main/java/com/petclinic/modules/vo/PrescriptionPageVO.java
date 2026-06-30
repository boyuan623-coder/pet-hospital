package com.petclinic.modules.vo;

import com.petclinic.modules.config.common.PrescriptionStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PrescriptionPageVO {

    private Long id;
    private Long medicalRecordId;
    private BigDecimal totalAmount;
    private PrescriptionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime dispensedAt;

    private Long petId;
    private String petName;
    private String ownerName;
    private String doctorName;
    private Integer itemCount;
}
