package com.petclinic.modules.vo;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class FollowUpVO {
        /**
         * 回访ID
         */
        private Long id;

        /**
         * 宠物ID
         */
        private Long petId;

        /**
         * 宠物名称
         */
        private String petName;

        /**
         * 主人ID
         */
        private Long ownerId;

        /**
         * 主人姓名
         */
        private String ownerName;

        /**
         * 医生ID
         */
        private Long doctorId;

        /**
         * 医生姓名
         */
        private String doctorName;

        /**
         * 病历ID
         */
        private Long medicalRecordId;

        /**
         * 病历号
         */
        private String medicalRecordNo;

        /**
         * 回访时间
         */
        private LocalDateTime followTime;

        /**
         * 回访渠道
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
         * 回访状态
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
    }

