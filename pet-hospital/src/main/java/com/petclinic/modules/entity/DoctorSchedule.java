package com.petclinic.modules.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


/**
 * <p>
 * 
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@Data
@TableName("doctor_schedule")
public class DoctorSchedule  {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID，自动增长
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 工作日期
     */
    private LocalDate workDate;

    /**
     * 开始时间
     */
    private LocalTime startTime;

    /**
     * 结束时间
     */
    private LocalTime endTime;

    /**
     * 可预约号源
     */
    private Integer capacity;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 逻辑删除标识
     */
    @TableLogic
    private Integer isDeleted;

}
