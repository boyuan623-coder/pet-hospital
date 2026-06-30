package com.petclinic.modules.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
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
@TableName("drug")
public class Drug  {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID，自动生成
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 商品规格
     */
    private String spec;

    /**
     * 计量单位
     */
    private String unit;

    /**
     * 商品价格
     */
    private BigDecimal price;

    /**
     * 预警阈值，用于库存预警
     */
    private Integer warningThreshold;

    /**
     * 状态标识
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 逻辑删除标识，用于软删除功能
     */
    @TableLogic
    private Integer isDeleted;

}
