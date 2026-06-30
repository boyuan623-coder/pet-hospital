package com.petclinic.modules.service;

import com.petclinic.modules.entity.Prescription;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petclinic.modules.entity.PrescriptionItem;
import com.petclinic.modules.vo.PageResult;
import com.petclinic.modules.vo.PrescriptionDetailVO;
import com.petclinic.modules.vo.PrescriptionPageVO;

import java.util.List;

public interface IPrescriptionService extends IService<Prescription> {

    void createWithItems(Prescription prescription, List<PrescriptionItem> items);

    void addItem(Long prescriptionId, PrescriptionItem item);

    PrescriptionDetailVO getDetail(Long prescriptionId);

    PageResult<PrescriptionPageVO> pageByStatus(String status, Integer pageNum, Integer pageSize);

    void dispense(Long prescriptionId, Long nurseId);
}
