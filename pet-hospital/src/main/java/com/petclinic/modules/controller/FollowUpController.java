package com.petclinic.modules.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petclinic.common.result.Result;
import com.petclinic.modules.dto.FollowUpQueryDTO;
import com.petclinic.modules.dto.FollowUpStatusDTO;
import com.petclinic.modules.entity.FollowUp;
import com.petclinic.modules.service.IFollowUpService;
import com.petclinic.modules.vo.FollowUpVO;
import com.petclinic.modules.vo.FollowupRelationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@RestController
@RequestMapping("/api/followUp")
@RequiredArgsConstructor
public class FollowUpController {

    private final IFollowUpService followUpService;

    /**
     * 新增回访
     */
    @PostMapping
    public Result<Void> add(@RequestBody FollowUp followUp) {
        followUpService.addFollowUp(followUp);
        return Result.success();
    }

    /**
     * 修改回访
     */
    @PutMapping
    public Result<Void> update(@RequestBody FollowUp followUp) {
        followUpService.updateFollowUp(followUp);
        return Result.success();
    }

    /**
     * 详情
     */
    @GetMapping("/{id}")
    public Result<FollowUpVO> detail(@PathVariable Long id) {
        return Result.success(followUpService.getDetail(id));
    }

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result<IPage<FollowUpVO>> page(FollowUpQueryDTO queryDTO) {
        return Result.success(followUpService.pageQuery(queryDTO));
    }

    /**
     * 删除
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        followUpService.deleteFollowUp(id);
        return Result.success();
    }

    /**
     * 标记已完成
     */
    @PutMapping("/finish")
    public Result<Void> finish(@RequestBody FollowUpStatusDTO dto) {
        followUpService.finishFollowUp(dto);
        return Result.success();
    }

    /**
     * 标记失败
     */
    @PutMapping("/fail")
    public Result<Void> fail(@RequestBody FollowUpStatusDTO dto) {
        followUpService.failFollowUp(dto);
        return Result.success();
    }

    /**
     * 标记需复诊
     */
    @PutMapping("/recheck")
    public Result<Void> recheck(@RequestBody FollowUpStatusDTO dto) {
        followUpService.markNeedRecheck(dto);
        return Result.success();
    }

    @GetMapping("/relation-options")
    public Result<List<FollowupRelationVO>> getRelationOptions() {
        return Result.success(followUpService.getRelationOptions());
    }
}