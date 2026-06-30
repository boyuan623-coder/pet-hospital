package com.petclinic.modules.dto;

import lombok.Data;

@Data
public class FollowUpStatusDTO {

    /**
     * 回访ID
     */
    private Long id;

    /**
     * 备注
     */
    private String remark;

    /**
     * 回访结果
     */
    private String result;
}
