package com.petclinic.modules.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * <p>
 * 
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@Data
@TableName("medical_record")
public class MedicalRecord  {

    private static final long serialVersionUID = 1L;

    /**
     * 医疗记录实体类
     * 用于存储宠物医疗就诊记录信息，包括主诉、检查结果、诊断结论和治疗方案等
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 预约ID
     * 关联预约表的主键，标识本次医疗记录对应的预约
     */
    private Long appointmentId;

    /**
     * 宠物ID
     * 关联宠物表的主键，标识接受诊疗的宠物
     */
    private Long petId;

    /**
     * 医生ID
     * 关联医生表的主键，标识执行诊疗的医生
     */
    private Long doctorId;

    /**
     * 主诉
     * 宠物主人描述的症状或就诊原因
     */
    private String chiefComplaint;

    /**
     * 检查结果
     * 医生对宠物进行检查后得出的检查结果
     */
    private String examResult;

    /**
     * 诊断结论
     * 医生根据检查结果做出的疾病诊断
     */
    private String diagnosis;

    /**
     * 治疗方案
     * 针对诊断结果制定的具体治疗措施和建议
     */
    private String treatmentPlan;

    /**
     * 创建时间
     * 记录首次创建的时间戳
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     * 记录最后修改的时间戳
     */
    private LocalDateTime updatedAt;

    /**
     * 逻辑删除标记
     * 用于软删除功能，0表示未删除，1表示已删除
     */
    @TableLogic
    private Integer isDeleted;

}
