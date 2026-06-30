package com.petclinic.modules.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petclinic.modules.dto.FollowUpQueryDTO;
import com.petclinic.modules.dto.FollowUpStatusDTO;
import com.petclinic.modules.entity.FollowUp;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petclinic.modules.vo.FollowUpVO;
import com.petclinic.modules.vo.FollowupRelationVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
public interface IFollowUpService extends IService<FollowUp> {
    /**
     * 新增回访
     */
    void addFollowUp(FollowUp followUp);

    /**
     * 修改回访
     */
    void updateFollowUp(FollowUp followUp);

    /**
     * 回访详情
     */
    FollowUpVO getDetail(Long id);

    /**
     * 分页查询
     */
    IPage<FollowUpVO> pageQuery(FollowUpQueryDTO queryDTO);

    /**
     * 删除回访（逻辑删除）
     */
    void deleteFollowUp(Long id);
    /**
     * 标记已完成
     */
    void finishFollowUp(FollowUpStatusDTO dto);

    /**
     * 标记回访失败
     */
    void failFollowUp(FollowUpStatusDTO dto);

    /**
     * 标记需要复诊
     */
    void markNeedRecheck(FollowUpStatusDTO dto);

    List<FollowupRelationVO> getRelationOptions();
}
