package com.petclinic.modules.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petclinic.common.exception.BusinessException;
import com.petclinic.common.exception.BusinessException;
import com.petclinic.modules.config.security.LoginUser;
import com.petclinic.modules.config.security.SecurityUtils;
import com.petclinic.modules.entity.Drug;
import com.petclinic.modules.entity.DrugStock;
import com.petclinic.modules.entity.DrugStockLog;
import com.petclinic.modules.mapper.DrugMapper;
import com.petclinic.modules.mapper.DrugStockLogMapper;
import com.petclinic.modules.mapper.DrugStockMapper;
import com.petclinic.modules.service.IDrugStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DrugStockServiceImpl
        extends ServiceImpl<DrugStockMapper, DrugStock>
        implements IDrugStockService {

    private final DrugMapper drugMapper;
    private final DrugStockLogMapper logMapper;

    /**
     * 入库
     */
    @Override
    @Transactional
    public void increase(Long drugId, Integer amount) {

        if (amount == null || amount <= 0) {
            throw new BusinessException("入库数量必须大于0");
        }

        Drug drug = drugMapper.selectById(drugId);

        if (drug == null) {
            throw new BusinessException("药品不存在");
        }

        if (drug.getStatus() == 0) {
            throw new BusinessException("药品已禁用，不能入库");
        }

        // 确保库存行存在
        ensureStockRow(drugId);

        // 原子更新库存 + 更新时间
        int updated = baseMapper.update(null,
                new LambdaUpdateWrapper<DrugStock>()
                        .eq(DrugStock::getDrugId, drugId)
                        .setSql("quantity = quantity + " + amount + ", updated_at = NOW()")
        );

        if (updated == 0) {
            throw new BusinessException("入库失败");
        }

        // 写日志
        insertLog(drugId, amount, "IN", null);
    }

    /**
     * 出库（医生开药）
     */
    @Override
    @Transactional
    public void decrease(Long drugId, Integer amount) {

        if (amount == null || amount <= 0) {
            throw new BusinessException("出库数量必须大于0");
        }

        Drug drug = drugMapper.selectById(drugId);

        if (drug == null) {
            throw new BusinessException("药品不存在");
        }

        if (drug.getStatus() == 0) {
            throw new BusinessException("药品已禁用，不能出库");
        }

        ensureStockRow(drugId);

        // 原子扣减库存（防止超扣）
        int updated = baseMapper.update(null,
                new LambdaUpdateWrapper<DrugStock>()
                        .eq(DrugStock::getDrugId, drugId)
                        .ge(DrugStock::getQuantity, amount)
                        .setSql("quantity = quantity - " + amount + ", updated_at = NOW()")
        );

        if (updated == 0) {
            throw new BusinessException("库存不足");
        }

        insertLog(drugId, -amount, "PRESCRIPTION", null);
    }

    /**
     * 确保库存表存在该药品行
     */
    private void ensureStockRow(Long drugId) {

        DrugStock stock = baseMapper.selectOne(
                new LambdaQueryWrapper<DrugStock>()
                        .eq(DrugStock::getDrugId, drugId)
        );

        if (stock == null) {
            DrugStock newStock = new DrugStock();
            newStock.setDrugId(drugId);
            newStock.setQuantity(0);
            baseMapper.insert(newStock);
        }
    }

    /**
     * 写库存日志
     */
    private void insertLog(Long drugId,
                           Integer changeQty,
                           String bizType,
                           Long bizId) {

        DrugStockLog log = new DrugStockLog();
        log.setDrugId(drugId);
        log.setChangeQty(changeQty);
        log.setBizType(bizType);
        log.setBizId(bizId);
        LoginUser loginUser = SecurityUtils.getLoginUserOrNull();
        if (loginUser != null) {
            log.setOperatorId(loginUser.getUser().getId());
        }
        logMapper.insert(log);
    }
}
