package com.petclinic.modules.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.petclinic.modules.config.common.AppointmentStatus;
import lombok.Data;


/**
 * <p>
 * 
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@Data
@TableName("appointment")
public class Appointment  {

    private static final long serialVersionUID = 1L;

    /**
     * 预约记录实体类
     * 用于管理宠物预约就诊相关信息
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 所有者ID - 关联宠物主人的唯一标识
     */
    private Long ownerId;

    /**
     * 宠物ID - 关联就诊宠物的唯一标识
     */
    private Long petId;

    /**
     * 医生ID - 关联接诊医生的唯一标识
     */
    private Long doctorId;

    /**
     * 排班ID - 关联医生排班时间的唯一标识
     */
    private Long scheduleId;

    /**
     * 预约时间 - 用户预约的具体就诊时间
     */
    private LocalDateTime appointmentTime;

    /**
     * 预约状态 - 表示预约当前的状态
     * PENDING/CONFIRMED/CANCELLED/COMPLETED
     */
    private AppointmentStatus status;

    /**
     * 备注信息 - 预约相关的额外说明或备注
     */
    private String remark;

    /**
     * 创建时间 - 记录首次创建的时间戳
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间 - 记录最后修改的时间戳
     */
    private LocalDateTime updatedAt;

    /**
     * 逻辑删除标记 - 用于软删除功能，标识记录是否已被删除
     */
    @TableLogic
    private Integer isDeleted;


    private BigDecimal fee;

    /**
     * 支付过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 支付成功时间
     */
    private LocalDateTime paidAt;
}
