package com.petclinic.modules.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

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
@TableName("sys_role")
public class SysRole  {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 角色编码：OWNER/DOCTOR/ADMIN/NURSE
     */
    private String code;


    private String name;


    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;


    /**
     * 逻辑删除标识：0-未删除，1-已删除
     */
    @TableLogic
    private Integer isDeleted;



}
