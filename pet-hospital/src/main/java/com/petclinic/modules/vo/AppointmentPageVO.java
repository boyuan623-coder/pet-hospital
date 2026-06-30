package com.petclinic.modules.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AppointmentPageVO {

    private Long id;

    private Long petId;
    private String petName;      // ⭐ 新增
    private String ownerName;
    private Long ownerId;
    private Long doctorId;
    private String doctorName;   // ⭐ 新增

    private LocalDateTime appointmentTime;
    private BigDecimal fee;
    /**
     * PENDING / CONFIRMED / FINISHED
     */
    private String status;

    /**
     * ⭐ 是否已填写病例（核心字段）
     * true  -> 修改病例
     * false -> 填写病例
     */
    private Boolean hasMedicalRecord;
}

