package com.petclinic.modules.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AvailableScheduleVO {

    private Long scheduleId;
    private Long doctorId;
    private String doctorName;

    private LocalDate workDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private Integer capacity;
    private Integer occupiedCount;
    private Integer availableCount;

    /**
     * 预约费用，可按你业务改
     */
    private BigDecimal fee;
}
