package com.petclinic.modules.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petclinic.modules.dto.FollowUpQueryDTO;
import com.petclinic.modules.entity.FollowUp;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petclinic.modules.vo.FollowUpVO;
import com.petclinic.modules.vo.FollowupRelationVO;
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
public interface FollowUpMapper extends BaseMapper<FollowUp> {
    /**
     * 联表分页查询
     */
    IPage<FollowUpVO> selectFollowUpVoPage(Page<FollowUpVO> page, @Param("query") FollowUpQueryDTO queryDTO);

    /**
     * 联表查询详情
     */
    FollowUpVO selectFollowUpVoById(@Param("id") Long id);

    List<FollowupRelationVO> selectRelationOptions();
}
