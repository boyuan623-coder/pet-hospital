package com.petclinic.modules.mapper;

import com.petclinic.modules.entity.SysRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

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
public interface SysRoleMapper extends BaseMapper<SysRole> {
    /**
     * 根据用户 ID 查询角色编码列表
     *
     * @param userId 用户的唯一标识
     * @return List<String> 角色编码列表，例如 ["OWNER", "USER"]
     *         仅返回未删除的角色（is_deleted = 0）
     */
    @Select("""
        SELECT r.code
        FROM sys_user_role ur
        JOIN sys_role r ON ur.role_id = r.id
        WHERE ur.user_id = #{userId}
          AND r.is_deleted = 0
    """)
    List<String> selectRoleCodesByUserId(Long userId);
}
