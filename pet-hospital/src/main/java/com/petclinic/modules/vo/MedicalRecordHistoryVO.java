package com.petclinic.modules.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MedicalRecordHistoryVO {

    private Long medicalRecordId;
    private Long appointmentId;

    private LocalDateTime appointmentTime;
    private LocalDateTime createdAt;
    private String chiefComplaint;
    private String diagnosis;
    private String treatmentPlan;
    private String doctorName;

    private Long prescriptionId;  // ⭐ 新增
}
