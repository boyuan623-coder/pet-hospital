package com.petclinic.modules.service;

import com.petclinic.modules.entity.Hospitalization;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
public interface IHospitalizationService extends IService<Hospitalization> {

    void discharge(Long id);
}
