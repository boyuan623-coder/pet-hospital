package com.petclinic.modules.mapper;

import com.petclinic.modules.entity.Prescription;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petclinic.modules.vo.PrescriptionPageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PrescriptionMapper extends BaseMapper<Prescription> {

    List<PrescriptionPageVO> selectPageByStatus(
            @Param("status") String status,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize
    );

    Long countByStatus(@Param("status") String status);
}
