package com.petclinic.modules.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petclinic.modules.entity.Appointment;
import com.petclinic.modules.entity.MedicalRecord;
import com.petclinic.modules.vo.AppointmentPageVO;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 预约服务接口
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
public interface IAppointmentService extends IService<Appointment> {

    /**
     * 分页查询预约（医生 / 管理员）
     */
    IPage<AppointmentPageVO> pageList(
            long current,
            long size,
            Long doctorId,
            String petName
    );

    /**
     * 完成预约（不涉及病例，如爽约 / 强制结束）
     */
    void finishAppointment(Long appointmentId);

    /**
     * 完成预约 + 保存病例（就诊完成）
     */
    @Transactional(rollbackFor = Exception.class)
    void finishAppointmentWithMedicalRecord(MedicalRecord record);

    /**
     * 取消预约
     */
    void cancelAppointment(Long appointmentId);

    /**
     * 根据医生 + 时间查询预约（时间冲突校验）
     */
    Appointment getByDoctorAndTime(Long doctorId, LocalDateTime time);

    /** 创建预约：含排班/状态/容量校验 */
    void createWithValidate(Appointment appointment);

    /**
     * 主人预约（锁号）
     */
    Long reserve(Appointment appointment);

    /**
     * 支付
     */
    void pay(Long appointmentId);

    /**
     * 超时关闭
     */
    void expireUnpaid();

    List<Map<String, Object>> getOwnerSchedule(String startDate, String endDate, String doctorName);

    IPage<AppointmentPageVO> ownerPageList(long current, long size, Long ownerId);
}

