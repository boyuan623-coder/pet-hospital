package com.petclinic.modules.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 宠物信息实体
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@Data
@TableName("pet")
public class Pet {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 宠物主人 user_id
     */
    private Long ownerId;

    /**
     * 宠物姓名
     */
    private String name;

    /**
     * 宠物种类：猫 / 狗 / 其他
     */
    private String species;

    /**
     * 品种
     */
    private String breed;

    /**
     * 性别：1-公，2-母，0-未知
     */
    private Byte gender;

    /**
     * 出生日期
     */
    private LocalDate birthday;

    /**
     * 体重（kg）
     */
    private BigDecimal weight;

    /**
     * 疫苗接种记录
     */
    private String vaccineRecord;

    /**
     * 既往病史
     */
    private String medicalHistory;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 逻辑删除标识：0-未删除，1-已删除
     */
    @TableLogic
    private Integer isDeleted;
}
