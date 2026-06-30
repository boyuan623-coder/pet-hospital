package com.petclinic.modules.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petclinic.modules.entity.Appointment;
import com.petclinic.modules.vo.AppointmentPageVO;
import com.petclinic.modules.vo.StatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {

    /* ======================= */
    /*        统计相关          */
    /* ======================= */

    List<StatisticsVO> statistics(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    List<StatisticsVO> statisticsPage(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize
    );

    Long statisticsCount(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    /* ======================= */
    /*      预约分页（核心）    */
    /* ======================= */

    /**
     * 医生 / 管理员分页查询预约
     * - 管理员：doctorId 传 null
     * - 医生：doctorId 传当前医生 ID
     */
    IPage<AppointmentPageVO> selectPage(
            IPage<AppointmentPageVO> page,
            @Param("doctorId") Long doctorId,
            @Param("petName") String petName
    );

    /**
     * 医生端：只看自己的预约（可选保留）
     */
    IPage<AppointmentPageVO> selectDoctorAppointmentPage(
            IPage<AppointmentPageVO> page,
            @Param("doctorId") Long doctorId
    );

    /**
     * 统计某排班已占用数量
     * 仅统计：
     * 1. 已确认
     * 2. 待支付但未超时
     */
    @Select("""
        SELECT COUNT(1)
        FROM appointment
        WHERE schedule_id = #{scheduleId}
          AND is_deleted = 0
          AND (
                status = 'CONFIRMED'
             OR (status = 'PENDING' AND expire_time > NOW())
          )
    """)
    Integer countOccupied(@Param("scheduleId") Long scheduleId);

    void expireUnpaid();

    IPage<AppointmentPageVO> selectOwnerPage(Page<AppointmentPageVO> page, Long ownerId);
}