package com.petclinic.modules.mapper;

import com.petclinic.modules.entity.Drug;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petclinic.modules.vo.DrugVO;
import org.apache.ibatis.annotations.Mapper;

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
public interface DrugMapper extends BaseMapper<Drug> {
    List<DrugVO> selectListWithStock();
}
