package com.petclinic.modules.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petclinic.modules.entity.Pet;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petclinic.modules.vo.PetSearchVO;
import com.petclinic.modules.vo.PetVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@Mapper
public interface PetMapper extends BaseMapper<Pet> {
    /**
     * 根据名称搜索宠物
     *
     * @param name 宠物名称，支持模糊匹配
     * @return List<PetSearchVO> 宠物搜索视图对象列表，包含匹配的宠物基本信息
     */
    List<PetSearchVO> searchByName(@Param("name") String name);

    /**
     * 分页查询宠物列表
     *
     * @param page MyBatis-Plus 分页对象，包含当前页码和每页大小
     * @param name 宠物名称（可选），用于模糊搜索过滤
     * @return IPage<PetVO> 分页结果，包含宠物视图对象列表和总记录数
     */
    IPage<PetVO> selectPetPage(
            IPage<PetVO> page,
            @Param("name") String name
    );

    /**
     * 根据名称搜索宠物
     *
     * @param name 宠物名称，支持模糊匹配
     * @return List<PetVO> 宠物视图对象列表，包含匹配的宠物详细信息
     */
// 按名称搜索
    List<PetVO> selectPetByName(@Param("name") String name);

    /**
     * 获取宠物选项列表
     *
     * @return List<PetVO> 宠物视图对象列表，包含所有宠物的基本信息，用于下拉选择等场景
     */
    List<PetVO> selectPetOptions();
}
