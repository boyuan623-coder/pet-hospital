package com.petclinic.modules.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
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
@TableName("drug_stock_log")
public class DrugStockLog  {

    private static final long serialVersionUID = 1L;

    /**
     * 库存变动记录实体类
     * 记录药品库存的增减变动情况，包括入库、出库、处方、调整等业务类型
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;


    private Long drugId;

    /**
     * 变动数量
     * +入库 -出库
     */
    private Integer changeQty;

    /**
     * 业务类型
     * IN/OUT/PRESCRIPTION/ADJUST
     */
    private String bizType;

    /**
     * 关联业务单据id
     * 关联业务单据id(处方/入库单等)
     */
    private Long bizId;


    private Long operatorId;


    private LocalDateTime createdAt;

    /**
     * 逻辑删除标识
     */
    @TableLogic
    private Integer isDeleted;

}
