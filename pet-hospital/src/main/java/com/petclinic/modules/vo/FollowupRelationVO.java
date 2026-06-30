package com.petclinic.modules.vo;

import lombok.Data;

@Data
public class FollowupRelationVO {

    private Long petId;
    private String petName;

    private Long ownerId;
    private String ownerName;

    private Long doctorId;
    private String doctorName;

    private Long medicalRecordId;
    private String recordNo;
}
