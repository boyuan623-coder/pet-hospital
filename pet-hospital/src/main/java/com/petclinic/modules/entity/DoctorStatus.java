package com.petclinic.modules.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("doctor_status")
public class DoctorStatus {

    @TableId
    private Long doctorId;

    private String status; // FREE / BUSY

    private LocalDateTime updatedAt;
}