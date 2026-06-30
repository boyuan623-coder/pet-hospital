package com.petclinic.modules.service;

import com.petclinic.modules.entity.DoctorSchedule;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petclinic.modules.vo.DayScheduleVO;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
public interface IDoctorScheduleService extends IService<DoctorSchedule> {
    /** 你现有功能：查询医生可预约排班（原接口保留） */
    List<DoctorSchedule> listAvailableByDoctor(Long doctorId);

    /** 医生工作台：查看自己未来7天排班（含半小时slot状态） */
    List<DayScheduleVO> getMyWeekSchedule(Long doctorId);

    /** 护士/用户：查看某医生某天的半小时slot状态 */
    DayScheduleVO getDoctorDaySchedule(Long doctorId, LocalDate date);

    /** 管理员：新增/修改排班（同一天可多段） */
    void saveSchedule(DoctorSchedule schedule);

    /** 管理员：删除排班（逻辑删或物理删按你项目习惯） */
    void removeSchedule(Long id);


}
