package com.petclinic.modules.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class FollowUpQueryDTO {

        /**
         * 当前页
         */
        private Long current = 1L;

        /**
         * 每页大小
         */
        private Long size = 10L;

        private Long petId;
        private String petName;
        private Long ownerId;
        private String ownerName;
        private Long doctorId;
        private String doctorName;
        private Long medicalRecordId;
        /**
         * 回访渠道
         */
        private String channel;

        /**
         * 回访结果
         */
        private String result;

        /**
         * 回访状态
         */
        private String status;

        /**
         * 是否需要复诊：0否 1是
         */
        private Integer needRecheck;

        /**
         * 开始回访时间
         */
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime startFollowTime;

        /**
         * 结束回访时间
         */
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime endFollowTime;
}