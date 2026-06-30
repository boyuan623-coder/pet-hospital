package com.petclinic.modules.service;

import com.petclinic.modules.entity.DrugStock;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
public interface IDrugStockService extends IService<DrugStock> {

    void increase(Long drugId, Integer amount);

    void decrease(Long drugId, Integer amount);
}
