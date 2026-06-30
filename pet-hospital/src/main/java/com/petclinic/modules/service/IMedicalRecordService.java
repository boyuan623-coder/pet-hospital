package com.petclinic.modules.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petclinic.modules.config.security.LoginUser;
import com.petclinic.modules.entity.MedicalRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petclinic.modules.vo.MedicalRecordHistoryVO;
import com.petclinic.modules.vo.MedicalRecordOwnerVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
public interface IMedicalRecordService extends IService<MedicalRecord> {
    /**
     * 根据 appointmentId 查询病例
     */
    MedicalRecord getByAppointmentId(Long appointmentId);

    /**
     * 第一次进入就诊页面时创建空病例
     */
    MedicalRecord createEmptyByAppointment(Long appointmentId);

    /**
     * 查询宠物历史病例（不区分权限，通用）
     */
    List<MedicalRecordHistoryVO> getHistoryByPet(Long petId);

    /**
     * 查询宠物历史病例（带权限）
     * - 管理员：看全部
     * - 医生：只看自己的
     */
    List<MedicalRecordHistoryVO> getHistoryByPet(Long petId, LoginUser loginUser);

    MedicalRecord getOrCreateByAppointment(Long appointmentId);

    IPage<MedicalRecordOwnerVO> ownerPageList(long current, long size, Long ownerId);
}
