package com.petclinic.modules.service;

import com.petclinic.modules.entity.Drug;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petclinic.modules.vo.DrugVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
public interface IDrugService extends IService<Drug> {
    List<DrugVO> listWithStock();
}
