package com.petclinic.modules.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petclinic.modules.entity.Pet;
import com.petclinic.modules.mapper.PetMapper;
import com.petclinic.modules.service.IPetService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petclinic.modules.vo.PetSearchVO;
import com.petclinic.modules.vo.PetVO;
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
public class PetServiceImpl
        extends ServiceImpl<PetMapper, Pet>
        implements IPetService {
    private final PetMapper petMapper;


    /**
     * 根据名称搜索宠物
     *
     * @param name 宠物名称，支持模糊匹配
     * @return List<PetSearchVO> 宠物搜索视图对象列表，包含匹配的宠物基本信息
     */
    @Override
    public List<PetSearchVO> searchByName(String name) {
        return petMapper.searchByName(name);
    }

    /**
     * 根据主人 ID 获取宠物列表
     *
     * @param ownerId 主人的唯一标识
     * @return List<PetVO> 宠物视图对象列表，按 ID 降序排列，包含宠物的基本信息：
     *         - id: 宠物 ID
     *         - name: 宠物名称
     *         - species: 物种
     *         - breed: 品种
     *         - ownerId: 主人 ID
     *         - gender: 性别
     *         - birthday: 生日
     */
    @Override
    public List<PetVO> listVOByOwnerId(Long ownerId) {
        // 查询指定主人的所有未删除宠物
        List<Pet> list = petMapper.selectList(
                new LambdaQueryWrapper<Pet>()
                        .select(
                                Pet::getId,
                                Pet::getName,
                                Pet::getSpecies,
                                Pet::getBreed,
                                Pet::getOwnerId,
                                Pet::getBirthday,
                                Pet::getGender
                        )
                        .eq(Pet::getIsDeleted, 0)
                        .eq(Pet::getOwnerId, ownerId)
                        .orderByDesc(Pet::getId)
        );

        // 将 Pet 实体转换为 PetVO 视图对象
        return list.stream().map(p -> {
            PetVO vo = new PetVO();
            vo.setId(p.getId());
            vo.setName(p.getName());
            vo.setSpecies(p.getSpecies());
            vo.setBreed(p.getBreed());
            vo.setOwnerId(p.getOwnerId());
            vo.setGender(p.getGender() == null ? null : Integer.valueOf(p.getGender()));
            vo.setBirthday(p.getBirthday());
            return vo;
        }).toList();
    }
}

