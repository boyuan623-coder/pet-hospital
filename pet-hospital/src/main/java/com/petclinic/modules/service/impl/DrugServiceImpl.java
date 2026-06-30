package com.petclinic.modules.service.impl;

import com.petclinic.modules.entity.Drug;
import com.petclinic.modules.mapper.DrugMapper;
import com.petclinic.modules.service.IDrugService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petclinic.modules.vo.DrugVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@Service
@RequiredArgsConstructor
public class DrugServiceImpl
        extends ServiceImpl<DrugMapper, Drug>
        implements IDrugService {

    private final DrugMapper drugMapper;

    /**
     * 获取药品列表及其库存信息
     *
     * @return List<DrugVO> 药品视图对象列表，包含药品基本信息和对应的库存数量
     */
    @Override
    public List<DrugVO> listWithStock() {
        return drugMapper.selectListWithStock();
    }
}

