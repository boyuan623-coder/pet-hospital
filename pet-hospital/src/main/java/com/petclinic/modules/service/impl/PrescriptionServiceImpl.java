package com.petclinic.modules.service.impl;

import com.petclinic.common.exception.BusinessException;
import com.petclinic.modules.config.common.PrescriptionStatus;
import com.petclinic.modules.entity.Drug;
import com.petclinic.modules.entity.DrugStock;
import com.petclinic.modules.entity.DrugStockLog;
import com.petclinic.modules.entity.Prescription;
import com.petclinic.modules.entity.PrescriptionItem;
import com.petclinic.modules.mapper.PrescriptionItemMapper;
import com.petclinic.modules.mapper.PrescriptionMapper;
import com.petclinic.modules.service.IDrugService;
import com.petclinic.modules.service.IDrugStockLogService;
import com.petclinic.modules.service.IDrugStockService;
import com.petclinic.modules.service.IPrescriptionItemService;
import com.petclinic.modules.service.IPrescriptionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petclinic.modules.vo.PageResult;
import com.petclinic.modules.vo.PrescriptionDetailVO;
import com.petclinic.modules.vo.PrescriptionItemVO;
import com.petclinic.modules.vo.PrescriptionPageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PrescriptionServiceImpl
        extends ServiceImpl<PrescriptionMapper, Prescription>
        implements IPrescriptionService {

    private final IPrescriptionItemService itemService;
    private final IDrugService drugService;
    private final IDrugStockService drugStockService;
    private final IDrugStockLogService drugStockLogService;
    private final PrescriptionItemMapper prescriptionItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createWithItems(Prescription prescription,
                                List<PrescriptionItem> items) {

        if (prescription == null) {
            throw new BusinessException("处方不能为空");
        }
        if (items == null || items.isEmpty()) {
            throw new BusinessException("处方明细不能为空");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PrescriptionItem item : items) {
            enrichItem(item);
            totalAmount = totalAmount.add(calcLineAmount(item));
        }

        prescription.setTotalAmount(totalAmount);
        prescription.setStatus(PrescriptionStatus.PENDING);
        if (prescription.getCreatedAt() == null) {
            prescription.setCreatedAt(LocalDateTime.now());
        }

        this.save(prescription);
        Long prescriptionId = prescription.getId();
        if (prescriptionId == null) {
            throw new BusinessException("处方创建失败");
        }

        for (PrescriptionItem item : items) {
            item.setPrescriptionId(prescriptionId);
            itemService.save(item);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addItem(Long prescriptionId, PrescriptionItem item) {
        Prescription prescription = getById(prescriptionId);
        if (prescription == null) {
            throw new BusinessException("处方不存在");
        }
        if (prescription.getStatus() != PrescriptionStatus.PENDING) {
            throw new BusinessException("仅待发药处方可追加药品");
        }

        item.setPrescriptionId(prescriptionId);
        enrichItem(item);
        itemService.save(item);

        BigDecimal currentTotal = prescription.getTotalAmount() != null
                ? prescription.getTotalAmount()
                : BigDecimal.ZERO;
        prescription.setTotalAmount(currentTotal.add(calcLineAmount(item)));
        updateById(prescription);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dispense(Long prescriptionId, Long nurseId) {
        Prescription prescription = getById(prescriptionId);
        if (prescription == null) {
            throw new BusinessException("处方不存在");
        }
        if (prescription.getStatus() != PrescriptionStatus.PENDING) {
            throw new BusinessException("该处方不可发药，当前状态：" + prescription.getStatus().getDesc());
        }

        List<PrescriptionItem> items = itemService.lambdaQuery()
                .eq(PrescriptionItem::getPrescriptionId, prescriptionId)
                .list();
        if (items == null || items.isEmpty()) {
            throw new BusinessException("处方明细为空，无法发药");
        }

        for (PrescriptionItem item : items) {
            Drug drug = drugService.getById(item.getDrugId());
            if (drug == null) {
                throw new BusinessException("药品不存在，drugId=" + item.getDrugId());
            }
            validateStock(item, drug);
            decreaseStockAndLog(prescriptionId, item);
        }

        prescription.setStatus(PrescriptionStatus.DISPENSED);
        prescription.setDispensedAt(LocalDateTime.now());
        prescription.setDispensedBy(nurseId);
        updateById(prescription);
    }

    @Override
    public PrescriptionDetailVO getDetail(Long id) {
        Prescription prescription = getById(id);
        if (prescription == null) {
            throw new BusinessException("处方不存在");
        }

        List<PrescriptionItemVO> items =
                prescriptionItemMapper.selectByPrescriptionId(id);

        PrescriptionDetailVO vo = new PrescriptionDetailVO();
        vo.setPrescription(prescription);
        vo.setItems(items);
        return vo;
    }

    @Override
    public PageResult<PrescriptionPageVO> pageByStatus(String status,
                                                       Integer pageNum,
                                                       Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<PrescriptionPageVO> records =
                baseMapper.selectPageByStatus(status, offset, pageSize);
        Long total = baseMapper.countByStatus(status);
        return new PageResult<>(records, total);
    }

    private void enrichItem(PrescriptionItem item) {
        if (item.getDrugId() == null) {
            throw new BusinessException("药品ID不能为空");
        }
        if (item.getQuantity() == null || item.getQuantity() <= 0) {
            throw new BusinessException("药品数量必须大于0");
        }

        Drug drug = drugService.getById(item.getDrugId());
        if (drug == null || (drug.getIsDeleted() != null && drug.getIsDeleted() == 1)) {
            throw new BusinessException("药品不存在，drugId=" + item.getDrugId());
        }

        if (item.getUnitPrice() == null) {
            if (drug.getPrice() == null) {
                throw new BusinessException("药品未设置价格：" + drug.getName());
            }
            item.setUnitPrice(drug.getPrice());
        }

        validateStock(item, drug);
    }

    private void validateStock(PrescriptionItem item, Drug drug) {
        var stock = drugStockService.lambdaQuery()
                .eq(DrugStock::getDrugId, item.getDrugId())
                .one();
        int available = stock == null ? 0 : stock.getQuantity();
        if (available < item.getQuantity()) {
            throw new BusinessException(
                    "药品库存不足：" + drug.getName() + "（需要 " + item.getQuantity()
                            + "，剩余 " + available + "）"
            );
        }
    }

    private BigDecimal calcLineAmount(PrescriptionItem item) {
        return item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
    }

    private void decreaseStockAndLog(Long prescriptionId, PrescriptionItem item) {
        drugStockService.decrease(item.getDrugId(), item.getQuantity());

        DrugStockLog log = new DrugStockLog();
        log.setDrugId(item.getDrugId());
        log.setChangeQty(-item.getQuantity());
        log.setBizType("PRESCRIPTION");
        log.setBizId(prescriptionId);
        drugStockLogService.save(log);
    }
}
