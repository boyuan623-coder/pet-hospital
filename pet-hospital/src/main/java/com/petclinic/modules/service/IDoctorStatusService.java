package com.petclinic.modules.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petclinic.modules.entity.DoctorStatus;

public interface IDoctorStatusService extends IService<DoctorStatus> {

    /** 设置医生状态为 BUSY（工作中，禁止预约） */
    void setBusy(Long doctorId);

    /** 设置医生状态为 FREE（空闲，可预约） */
    void setFree(Long doctorId);

    /** 获取医生状态（若没有记录默认 FREE） */
    DoctorStatus getOrInit(Long doctorId);
}

