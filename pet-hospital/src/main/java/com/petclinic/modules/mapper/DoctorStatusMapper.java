package com.petclinic.modules.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petclinic.modules.entity.DoctorStatus;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DoctorStatusMapper extends BaseMapper<DoctorStatus> {
}
