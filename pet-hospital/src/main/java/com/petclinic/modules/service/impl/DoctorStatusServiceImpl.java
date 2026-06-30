package com.petclinic.modules.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petclinic.modules.config.common.DoctorWorkStatus;
import com.petclinic.modules.entity.DoctorStatus;
import com.petclinic.modules.mapper.DoctorStatusMapper;
import com.petclinic.modules.service.IDoctorStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DoctorStatusServiceImpl
        extends ServiceImpl<DoctorStatusMapper, DoctorStatus>
        implements IDoctorStatusService {

    @Override
    public void setBusy(Long doctorId) {
        saveOrUpdate(build(doctorId, DoctorWorkStatus.BUSY.name()));
    }

    @Override
    public void setFree(Long doctorId) {
        saveOrUpdate(build(doctorId, DoctorWorkStatus.FREE.name()));
    }

    @Override
    public DoctorStatus getOrInit(Long doctorId) {
        DoctorStatus s = getById(doctorId);
        if (s != null) return s;

        // 默认插入 FREE
        s = build(doctorId, DoctorWorkStatus.FREE.name());
        save(s);
        return s;
    }

    private DoctorStatus build(Long doctorId, String status) {
        DoctorStatus s = new DoctorStatus();
        s.setDoctorId(doctorId);
        s.setStatus(status);
        s.setUpdatedAt(LocalDateTime.now());
        return s;
    }
}


