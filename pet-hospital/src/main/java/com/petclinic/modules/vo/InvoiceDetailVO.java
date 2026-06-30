package com.petclinic.modules.vo;

import com.petclinic.modules.config.common.InvoiceStatus;
import com.petclinic.modules.entity.Invoice;
import lombok.Data;

import java.util.List;

@Data
public class InvoiceDetailVO {

    private Invoice invoice;
    private String petName;
    private String ownerName;
    private String doctorName;
    private List<PrescriptionItemVO> items;
}
