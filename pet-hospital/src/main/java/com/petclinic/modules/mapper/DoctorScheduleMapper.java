package com.petclinic.modules.mapper;

import com.petclinic.modules.entity.DoctorSchedule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@Mapper
public interface DoctorScheduleMapper extends BaseMapper<DoctorSchedule> {
    @Select("SELECT * FROM doctor_schedule WHERE id = #{id} FOR UPDATE")
    DoctorSchedule selectByIdForUpdate(@Param("id") Long id);
}
