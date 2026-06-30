package com.petclinic.modules.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petclinic.common.exception.BusinessException;
import com.petclinic.modules.config.security.LoginUser;
import com.petclinic.modules.entity.Appointment;
import com.petclinic.modules.entity.MedicalRecord;
import com.petclinic.modules.mapper.AppointmentMapper;
import com.petclinic.modules.mapper.MedicalRecordMapper;
import com.petclinic.modules.service.IAppointmentService;
import com.petclinic.modules.service.IMedicalRecordService;
import com.petclinic.modules.vo.MedicalRecordHistoryVO;
import com.petclinic.modules.vo.MedicalRecordOwnerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalRecordServiceImpl
        extends ServiceImpl<MedicalRecordMapper, MedicalRecord>
        implements IMedicalRecordService {

    private final MedicalRecordMapper medicalRecordMapper;
    private final AppointmentMapper appointmentMapper;

    @Override
    public MedicalRecord getByAppointmentId(Long appointmentId) {
        return this.getOne(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getAppointmentId, appointmentId)
                        .last("limit 1")
        );
    }

    /**
     * 第一次进入就诊页面时创建空病例
     */
    @Override
    public MedicalRecord createEmptyByAppointment(Long appointmentId) {

        MedicalRecord exist = getByAppointmentId(appointmentId);
        if (exist != null) {
            return exist;
        }

        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null || (appointment.getIsDeleted() != null && appointment.getIsDeleted() == 1)) {
            throw new BusinessException("预约不存在");
        }

        MedicalRecord record = new MedicalRecord();
        record.setAppointmentId(appointment.getId());
        record.setPetId(appointment.getPetId());
        record.setDoctorId(appointment.getDoctorId());
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        record.setIsDeleted(0);

        this.save(record);
        return record;
    }

    /**
     * 查询宠物历史病例（通用）
     */
    @Override
    public List<MedicalRecordHistoryVO> getHistoryByPet(Long petId) {
        return medicalRecordMapper.selectHistoryByPet(petId, null, true);
    }

    /**
     * 查询宠物历史病例（带权限）
     */
    @Override
    public List<MedicalRecordHistoryVO> getHistoryByPet(Long petId, LoginUser loginUser) {

        boolean isAdmin = loginUser.getAuthorities()
                .stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

        Long doctorId = isAdmin ? null : loginUser.getUser().getId();

        return medicalRecordMapper.selectHistoryByPet(
                petId,
                doctorId,
                isAdmin
        );
    }

    @Override
    @Transactional
    public MedicalRecord getOrCreateByAppointment(Long appointmentId) {

        MedicalRecord record = lambdaQuery()
                .eq(MedicalRecord::getAppointmentId, appointmentId)
                .orderByAsc(MedicalRecord::getId)
                .last("LIMIT 1")
                .one();

        if (record != null) {
            return record;
        }

        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null || (appointment.getIsDeleted() != null && appointment.getIsDeleted() == 1)) {
            throw new BusinessException("预约不存在");
        }

        MedicalRecord newRecord = new MedicalRecord();
        newRecord.setAppointmentId(appointment.getId());
        newRecord.setPetId(appointment.getPetId());
        newRecord.setDoctorId(appointment.getDoctorId());
        newRecord.setCreatedAt(LocalDateTime.now());
        newRecord.setUpdatedAt(LocalDateTime.now());
        newRecord.setIsDeleted(0);

        save(newRecord);
        return newRecord;
    }

    @Override
    public IPage<MedicalRecordOwnerVO> ownerPageList(long current, long size, Long ownerId) {
        Page<MedicalRecordOwnerVO> page = new Page<>(current, size);
        return medicalRecordMapper.selectOwnerPage(page, ownerId);
    }
}