package com.petclinic.modules.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AppointmentPayVO {

    private Long appointmentId;
    private Long petId;
    private Long doctorId;
    private String doctorName;

    private LocalDateTime appointmentTime;
    private String status;

    private BigDecimal fee;
    private LocalDateTime expireTime;
    private LocalDateTime paidAt;

    private String remark;
}
