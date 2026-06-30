package com.petclinic.modules.vo;

import lombok.Data;

import java.time.LocalTime;

@Data
public class TimeSlotVO {

    private LocalTime time;

    private String status;
    // FREE / FULL / BOOKED / BUSY

    /** 该时段剩余号源（可选，前端好用） */
    private Integer remaining;
}