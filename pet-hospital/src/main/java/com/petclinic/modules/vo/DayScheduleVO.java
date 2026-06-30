package com.petclinic.modules.vo;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class DayScheduleVO {

    private LocalDate date;

    private List<TimeSlotVO> slots;
}
