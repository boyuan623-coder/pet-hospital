package com.petclinic.modules.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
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
@TableName("follow_up")
public class FollowUp implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 宠物ID
     */
    private Long petId;

    /**
     * 主人ID
     */
    private Long ownerId;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 病历ID
     */
    private Long medicalRecordId;

    /**
     * 回访时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime followTime;

    /**
     * 回访渠道：PHONE / WECHAT / ONSITE
     */
    private String channel;

    /**
     * 回访内容
     */
    private String content;

    /**
     * 回访结果
     */
    private String result;

    /**
     * 回访状态：PENDING / FINISHED / FAILED / RECHECK
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否需要复诊：0否 1是
     */
    private Integer needRecheck;

    /**
     * 创建时间
     */

    private LocalDateTime createdAt;

    /**
     * 逻辑删除：0未删除 1已删除
     */
    @TableLogic
    private Integer isDeleted;
}