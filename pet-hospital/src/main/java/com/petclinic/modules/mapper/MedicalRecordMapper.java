package com.petclinic.modules.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petclinic.modules.entity.MedicalRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petclinic.modules.vo.MedicalRecordHistoryVO;
import com.petclinic.modules.vo.MedicalRecordOwnerVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@Mapper
public interface MedicalRecordMapper extends BaseMapper<MedicalRecord> {

    MedicalRecord selectByAppointmentId(@Param("appointmentId") Long appointmentId);

    List<MedicalRecordHistoryVO> selectHistoryByPet(
            @Param("petId") Long petId,
            @Param("doctorId") Long doctorId,
            @Param("isAdmin") Boolean isAdmin
    );


    IPage<MedicalRecordOwnerVO> selectOwnerPage(Page<MedicalRecordOwnerVO> page, Long ownerId);
}
