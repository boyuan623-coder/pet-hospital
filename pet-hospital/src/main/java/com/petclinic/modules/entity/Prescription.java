package com.petclinic.modules.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.petclinic.modules.config.common.PrescriptionStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;


/**
 * <p>
 * 
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@Data
@TableName("prescription")
public class Prescription  {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID，自动增长
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;


    /**
     * 医疗记录ID
     */
    private Long medicalRecordId;


    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 处方状态
     */
    private PrescriptionStatus status;

    /**
     * 发药时间
     */
    private LocalDateTime dispensedAt;

    /**
     * 发药护士
     */
    private Long dispensedBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 逻辑删除标识：0-未删除，1-已删除
     */
    @TableLogic
    private Integer isDeleted;
}
