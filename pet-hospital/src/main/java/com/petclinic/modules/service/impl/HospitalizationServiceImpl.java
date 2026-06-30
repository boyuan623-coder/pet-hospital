package com.petclinic.modules.service.impl;

import com.petclinic.common.exception.BusinessException;
import com.petclinic.modules.entity.Hospitalization;
import com.petclinic.modules.mapper.HospitalizationMapper;
import com.petclinic.modules.service.IHospitalizationService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class HospitalizationServiceImpl extends ServiceImpl<HospitalizationMapper, Hospitalization> implements IHospitalizationService {

    @Override
    public void discharge(Long id) {
        Hospitalization hospitalization = this.getById(id);

        if (hospitalization == null) {
            throw new BusinessException("住院记录不存在");
        }

        hospitalization.setStatus("OUT");
        this.updateById(hospitalization);
    }
}
