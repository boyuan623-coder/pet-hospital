package com.petclinic.modules.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petclinic.modules.dto.InvoicePayDTO;
import com.petclinic.modules.entity.Invoice;
import com.petclinic.modules.vo.InvoiceDetailVO;
import com.petclinic.modules.vo.PageResult;
import com.petclinic.modules.vo.InvoicePageVO;

public interface IInvoiceService extends IService<Invoice> {

    Invoice createFromPrescription(Long prescriptionId);

    void pay(Long invoiceId, InvoicePayDTO dto, Long operatorId);

    PageResult<InvoicePageVO> page(String status, Integer pageNum, Integer pageSize);

    InvoiceDetailVO getDetail(Long invoiceId);
}
