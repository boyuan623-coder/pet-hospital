package com.petclinic.modules.controller;

import com.petclinic.common.result.Result;
import com.petclinic.modules.config.security.SecurityUtils;
import com.petclinic.modules.dto.InvoicePayDTO;
import com.petclinic.modules.entity.Invoice;
import com.petclinic.modules.service.IInvoiceService;
import com.petclinic.modules.vo.InvoiceDetailVO;
import com.petclinic.modules.vo.InvoicePageVO;
import com.petclinic.modules.vo.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
@PreAuthorize("hasAnyRole('NURSE','ADMIN')")
@RequiredArgsConstructor
public class InvoiceController {

    private final IInvoiceService invoiceService;

    @PostMapping("/from-prescription/{prescriptionId}")
    public Result<Invoice> createFromPrescription(@PathVariable Long prescriptionId) {
        return Result.success(invoiceService.createFromPrescription(prescriptionId));
    }

    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id, @RequestBody InvoicePayDTO dto) {
        Long operatorId = SecurityUtils.getLoginUser().getUser().getId();
        invoiceService.pay(id, dto, operatorId);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult<InvoicePageVO>> page(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return Result.success(invoiceService.page(status, pageNum, pageSize));
    }

    @GetMapping("/{id}/detail")
    public Result<InvoiceDetailVO> detail(@PathVariable Long id) {
        return Result.success(invoiceService.getDetail(id));
    }
}
