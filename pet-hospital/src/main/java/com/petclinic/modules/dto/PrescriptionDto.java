package com.petclinic.modules.dto;

import com.petclinic.modules.entity.Prescription;
import com.petclinic.modules.entity.PrescriptionItem;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
public class PrescriptionDto {

    /**
     * 处方主表
     */
    private Prescription prescription;

    /**
     * 处方明细列表
     */
    private List<PrescriptionItem> items;
}
