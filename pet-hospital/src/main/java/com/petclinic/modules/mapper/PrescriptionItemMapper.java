package com.petclinic.modules.mapper;

import com.petclinic.modules.entity.PrescriptionItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petclinic.modules.vo.PrescriptionItemVO;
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
public interface PrescriptionItemMapper extends BaseMapper<PrescriptionItem> {

    List<PrescriptionItemVO> selectByPrescriptionId(Long id);
}
