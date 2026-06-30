package com.petclinic.modules.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AppointmentReserveDTO {
    /**
     * 宠物ID
     */
    private Long petId;

    /**
     * 排班ID
     */
    private Long scheduleId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 可选，不传就走默认挂号费
     */
    private BigDecimal fee;
}
