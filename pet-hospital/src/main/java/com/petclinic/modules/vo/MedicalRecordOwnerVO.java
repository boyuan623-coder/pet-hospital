package com.petclinic.modules.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MedicalRecordOwnerVO {

    private Long id;

    /**
     * 病历号
     */
    private Long medicalRecordId;

    /**
     * 预约ID
     */
    private Long appointmentId;

    /**
     * 宠物ID
     */
    private Long petId;

    /**
     * 宠物名称
     */
    private String petName;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 就诊时间
     */
    private LocalDateTime appointmentTime;

    /**
     * 主诉
     */
    private String chiefComplaint;

    /**
     * 检查结果
     */
    private String examResult;

    /**
     * 诊断结果
     */
    private String diagnosis;

    /**
     * 治疗方案
     */
    private String treatmentPlan;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}