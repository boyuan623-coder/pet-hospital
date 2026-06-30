package com.petclinic.modules.service;

import com.petclinic.modules.entity.Pet;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petclinic.modules.vo.PetSearchVO;
import com.petclinic.modules.vo.PetVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
public interface IPetService extends IService<Pet> {
    List<PetSearchVO> searchByName(String name);
    List<PetVO> listVOByOwnerId(Long ownerId);
}
