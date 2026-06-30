package com.petclinic.modules.vo;

import com.petclinic.modules.entity.Prescription;
import com.petclinic.modules.entity.PrescriptionItem;
import lombok.Data;

import java.util.List;

@Data
public class PrescriptionDetailVO {

    /**
     * 处方主信息
     */
    private Prescription prescription;

    /**
     * 处方明细列表
     */
    private List<PrescriptionItemVO> items;
}
