package com.petclinic.modules.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petclinic.modules.config.security.LoginUser;
import com.petclinic.modules.config.security.SecurityUtils;
import com.petclinic.modules.dto.FollowUpQueryDTO;
import com.petclinic.modules.dto.FollowUpStatusDTO;
import com.petclinic.modules.entity.FollowUp;
import com.petclinic.modules.mapper.FollowUpMapper;
import com.petclinic.modules.service.IFollowUpService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petclinic.common.exception.BusinessException;
import com.petclinic.modules.vo.FollowUpVO;
import com.petclinic.modules.vo.FollowupRelationVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@Service
public class FollowUpServiceImpl extends ServiceImpl<FollowUpMapper, FollowUp> implements IFollowUpService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_FINISHED = "FINISHED";
    private static final String STATUS_FAILED = "FAILED";
    private static final String STATUS_RECHECK = "RECHECK";

    /**
     * 添加回访记录
     *
     * @param followUp 回访对象，包含回访的基本信息
     *                 - id: 新增时会被设置为 null，由数据库生成
     *                 - status: 回访状态，如果为空则默认为 PENDING（待处理）
     *                 - needRecheck: 是否需要复诊，如果为空则默认为 0（否）
     *                 - createdAt: 创建时间，如果为空则设置为当前时间
     *                 - isDeleted: 删除标记，如果为空则默认为 0（未删除）
     */
    @Override
    public void addFollowUp(FollowUp followUp) {
        validateBase(followUp, false);

        followUp.setId(null);

        if (!StringUtils.hasText(followUp.getStatus())) {
            followUp.setStatus(STATUS_PENDING);
        } else {
            followUp.setStatus(normalizeStatus(followUp.getStatus()));
        }

        if (followUp.getNeedRecheck() == null) {
            followUp.setNeedRecheck(0);
        }

        if (followUp.getCreatedAt() == null) {
            followUp.setCreatedAt(LocalDateTime.now());
        }

        if (followUp.getIsDeleted() == null) {
            followUp.setIsDeleted(0);
        }

        this.save(followUp);
    }

    /**
     * 更新回访记录
     *
     * @param followUp 回访对象，必须包含有效的 id
     *                 - id: 回访记录的唯一标识，不能为空
     *                 - status: 回访状态，如果为空则保持数据库原有值
     *                 - needRecheck: 是否需要复诊，如果为空则保持数据库原有值
     *                 - createdAt: 创建时间，如果为空则保持数据库原有值
     *                 - isDeleted: 删除标记，如果为空则保持数据库原有值
     * @throws RuntimeException 当 followUp 为 null、id 为 null 或回访记录不存在时抛出
     */
    @Override
    public void updateFollowUp(FollowUp followUp) {
        // 验证参数有效性
        if (followUp == null || followUp.getId() == null) {
            throw new BusinessException("回访 ID 不能为空");
        }

        // 检查数据库中是否存在该回访记录
        FollowUp dbFollowUp = this.getById(followUp.getId());
        if (dbFollowUp == null) {
            throw new BusinessException("回访记录不存在");
        }

        validateBase(followUp, true);

        // 状态字段处理：如果提供了新状态则标准化，否则保持原值
        if (StringUtils.hasText(followUp.getStatus())) {
            followUp.setStatus(normalizeStatus(followUp.getStatus()));
        } else {
            followUp.setStatus(dbFollowUp.getStatus());
        }

        // 其他字段如果为空则保持数据库原有值
        if (followUp.getNeedRecheck() == null) {
            followUp.setNeedRecheck(dbFollowUp.getNeedRecheck());
        }

        if (followUp.getCreatedAt() == null) {
            followUp.setCreatedAt(dbFollowUp.getCreatedAt());
        }

        if (followUp.getIsDeleted() == null) {
            followUp.setIsDeleted(dbFollowUp.getIsDeleted());
        }

        this.updateById(followUp);
    }

    /**
     * 获取回访记录详情
     *
     * @param id 回访记录的唯一标识
     * @return FollowUpVO 回访记录的视图对象，包含关联的宠物、主人、医生等信息
     * @throws RuntimeException 当 id 为 null 或回访记录不存在时抛出
     */
    @Override
    public FollowUpVO getDetail(Long id) {
        if (id == null) {
            throw new BusinessException("回访 ID 不能为空");
        }
        FollowUpVO vo = this.baseMapper.selectFollowUpVoById(id);
        if (vo == null) {
            throw new BusinessException("回访记录不存在");
        }
        return vo;
    }

    /**
     * 分页查询回访记录
     *
     * @param queryDTO 查询条件对象，包含分页参数和过滤条件
     *                 - current: 当前页码
     *                 - size: 每页大小
     *                 - status: 回访状态（可选），会自动标准化
     *                 - channel: 回访渠道（可选），会自动转换为大写
     *                 - ownerId: 宠物主人 ID（可选），根据用户角色自动设置
     * @return IPage<FollowUpVO> 分页结果，包含回访记录的视图对象列表
     * 根据用户角色进行数据权限控制：
     * - 宠物主人（OWNER/ROLE_OWNER）：只能查看自己的回访记录
     * - 管理员、医生：可以查看所有回访记录
     */
    @Override
    public IPage<FollowUpVO> pageQuery(FollowUpQueryDTO queryDTO) {
        Page<FollowUpVO> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());

        LoginUser loginUser = SecurityUtils.getLoginUser();

        // 只限制宠物主人；管理员、医生查看全部
        boolean isOwner = loginUser.getAuthorities() != null
                && loginUser.getAuthorities().stream().anyMatch(auth ->
                "OWNER".equalsIgnoreCase(auth.getAuthority())
                        || "ROLE_OWNER".equalsIgnoreCase(auth.getAuthority()));

        if (isOwner) {
            queryDTO.setOwnerId(loginUser.getUserId());
        } else {
            // 防止管理员/医生前端误传 ownerId 被限制
            queryDTO.setOwnerId(null);
        }

        // 标准化查询条件
        if (StringUtils.hasText(queryDTO.getStatus())) {
            queryDTO.setStatus(normalizeStatus(queryDTO.getStatus()));
        }
        if (StringUtils.hasText(queryDTO.getChannel())) {
            queryDTO.setChannel(queryDTO.getChannel().trim().toUpperCase());
        }

        return this.baseMapper.selectFollowUpVoPage(page, queryDTO);
    }


    /**
     * 删除回访记录
     *
     * @param id 回访记录的唯一标识
     * @throws RuntimeException 当 id 为 null 或回访记录不存在时抛出
     */
    @Override
    public void deleteFollowUp(Long id) {
        if (id == null) {
            throw new BusinessException("回访 ID 不能为空");
        }
        FollowUp followUp = this.getById(id);
        if (followUp == null) {
            throw new BusinessException("回访记录不存在");
        }
        this.removeById(id);
    }

    /**
     * 完成回访记录
     *
     * @param dto 状态更新 DTO，包含回访 ID 和可选的备注、结果信息
     *            - id: 回访记录 ID，不能为空
     *            - remark: 备注信息（可选），会自动去除首尾空格
     *            - result: 回访结果（可选），会自动去除首尾空格
     * @throws RuntimeException 当回访记录不存在时抛出
     */
    @Override
    public void finishFollowUp(FollowUpStatusDTO dto) {
        FollowUp followUp = getExisting(dto.getId());
        followUp.setStatus(STATUS_FINISHED);
        followUp.setNeedRecheck(0);
        if (StringUtils.hasText(dto.getRemark())) {
            followUp.setRemark(dto.getRemark().trim());
        }
        if (StringUtils.hasText(dto.getResult())) {
            followUp.setResult(dto.getResult().trim());
        }

        this.updateById(followUp);
    }

    /**
     * 标记回访为失败状态
     *
     * @param dto 状态更新 DTO，包含回访 ID 和可选的备注、结果信息
     *            - id: 回访记录 ID，不能为空
     *            - remark: 备注信息（可选），会自动去除首尾空格
     *            - result: 回访结果（可选），会自动去除首尾空格
     * @throws RuntimeException 当回访记录不存在时抛出
     */
    @Override
    public void failFollowUp(FollowUpStatusDTO dto) {
        FollowUp followUp = getExisting(dto.getId());
        followUp.setStatus(STATUS_FAILED);

        if (StringUtils.hasText(dto.getRemark())) {
            followUp.setRemark(dto.getRemark().trim());
        }
        if (StringUtils.hasText(dto.getResult())) {
            followUp.setResult(dto.getResult().trim());
        }

        this.updateById(followUp);
    }

    /**
     * 标记回访需要复诊
     *
     * @param dto 状态更新 DTO，包含回访 ID 和可选的备注、结果信息
     *            - id: 回访记录 ID，不能为空
     *            - remark: 备注信息（可选），会自动去除首尾空格
     *            - result: 回访结果（可选），会自动去除首尾空格
     * @throws RuntimeException 当回访记录不存在时抛出
     */
    @Override
    public void markNeedRecheck(FollowUpStatusDTO dto) {
        FollowUp followUp = getExisting(dto.getId());
        followUp.setStatus(STATUS_RECHECK);
        followUp.setNeedRecheck(1);

        if (StringUtils.hasText(dto.getRemark())) {
            followUp.setRemark(dto.getRemark().trim());
        }
        if (StringUtils.hasText(dto.getResult())) {
            followUp.setResult(dto.getResult().trim());
        }

        this.updateById(followUp);
    }

    /**
     * 获取回访关联选项列表
     *
     * @return List<FollowupRelationVO> 关联选项列表，包含宠物、主人、医生、病历等基础信息
     * 用于前端下拉选择等场景
     */
    @Override
    public List<FollowupRelationVO> getRelationOptions() {
        return baseMapper.selectRelationOptions();
    }

    /**
     * 获取存在的回访记录
     *
     * @param id 回访记录的唯一标识
     * @return FollowUp 存在的回访对象
     * @throws RuntimeException 当 id 为 null 或回访记录不存在时抛出
     */
    private FollowUp getExisting(Long id) {
        if (id == null) {
            throw new BusinessException("回访 ID 不能为空");
        }
        FollowUp followUp = this.getById(id);
        if (followUp == null) {
            throw new BusinessException("回访记录不存在");
        }
        return followUp;
    }

    /**
     * 验证回访基础参数
     *
     * @param followUp 回访对象，不能为 null
     * @param isUpdate 是否为更新操作
     *                 - true: 更新操作，不强制设置 createdAt 和 isDeleted
     *                 - false: 新增操作，需要设置 createdAt 和 isDeleted 默认值
     * @throws RuntimeException 当必填字段为空或字段值不合法时抛出
     *                          必填字段包括：petId、ownerId、doctorId、medicalRecordId、followTime、channel、content、result
     *                          channel 仅支持：PHONE、WECHAT、ONSITE
     *                          needRecheck 只能为 0 或 1
     *                          status 会自动标准化，仅支持：PENDING、FINISHED、FAILED、RECHECK
     */
    private void validateBase(FollowUp followUp, boolean isUpdate) {
        if (followUp == null) {
            throw new BusinessException("回访参数不能为空");
        }
        if (followUp.getPetId() == null) {
            throw new BusinessException("宠物 ID 不能为空");
        }
        if (followUp.getOwnerId() == null) {
            throw new BusinessException("主人 ID 不能为空");
        }
        if (followUp.getDoctorId() == null) {
            throw new BusinessException("医生 ID 不能为空");
        }
        if (followUp.getMedicalRecordId() == null) {
            throw new BusinessException("病历 ID 不能为空");
        }
        if (followUp.getFollowTime() == null) {
            throw new BusinessException("回访时间不能为空");
        }
        if (!StringUtils.hasText(followUp.getChannel())) {
            throw new BusinessException("回访渠道不能为空");
        }
        if (!StringUtils.hasText(followUp.getContent())) {
            throw new BusinessException("回访内容不能为空");
        }
        if (!StringUtils.hasText(followUp.getResult())) {
            throw new BusinessException("回访结果不能为空");
        }

        // 标准化回访渠道
        String channel = followUp.getChannel().trim().toUpperCase();
        if (!"PHONE".equals(channel) && !"WECHAT".equals(channel) && !"ONSITE".equals(channel)) {
            throw new BusinessException("回访渠道仅支持：PHONE、WECHAT、ONSITE");
        }
        followUp.setChannel(channel);

        // 验证复诊标记
        if (followUp.getNeedRecheck() != null && followUp.getNeedRecheck() != 0 && followUp.getNeedRecheck() != 1) {
            throw new BusinessException("是否需要复诊只能为 0 或 1");
        }

        // 标准化状态
        if (StringUtils.hasText(followUp.getStatus())) {
            followUp.setStatus(normalizeStatus(followUp.getStatus()));
        }

        // 新增操作时设置默认值
        if (!isUpdate) {
            if (followUp.getCreatedAt() == null) {
                followUp.setCreatedAt(LocalDateTime.now());
            }
            if (followUp.getIsDeleted() == null) {
                followUp.setIsDeleted(0);
            }
        }
    }

    /**
     * 标准化回访状态
     *
     * @param status 原始状态字符串
     * @return String 标准化后的大写状态
     * @throws RuntimeException 当状态为空或不合法时抛出
     *                          支持的状态：PENDING（待处理）、FINISHED（已完成）、FAILED（已失败）、RECHECK（需复诊）
     */
    private String normalizeStatus(String status) {
        if (!StringUtils.hasText(status)) {
            throw new BusinessException("回访状态不能为空");
        }
        String s = status.trim().toUpperCase();
        if (!STATUS_PENDING.equals(s)
                && !STATUS_FINISHED.equals(s)
                && !STATUS_FAILED.equals(s)
                && !STATUS_RECHECK.equals(s)) {
            throw new BusinessException("回访状态仅支持：PENDING、FINISHED、FAILED、RECHECK");
        }
        return s;
    }

    /**
     * 标准化回访状态（允许空值）
     *
     * @param status 原始状态字符串
     * @return String 标准化后的大写状态，如果输入为空则返回 null
     */
    private String normalizeStatusNullable(String status) {
        if (!StringUtils.hasText(status)) {
            return null;
        }
        return normalizeStatus(status);
    }
}