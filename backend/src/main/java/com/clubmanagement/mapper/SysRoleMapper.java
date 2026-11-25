package com.clubmanagement.mapper;

import com.clubmanagement.entity.SysRole;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 角色Mapper接口
 */
public interface SysRoleMapper {

    /** 查询所有角色 */
    List<SysRole> findAll();

    /** 根据ID查询角色 */
    SysRole findById(@Param("id") Long id);

    /** 根据用户ID查询角色 */
    SysRole findByUserId(@Param("userId") Long userId);

    /** 新增角色 */
    int insert(SysRole role);

    /** 更新角色 */
    int update(SysRole role);

    /** 删除角色 */
    int deleteById(@Param("id") Long id);

    /** 新增用户角色关联 */
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /** 删除用户角色关联 */
    int deleteUserRole(@Param("userId") Long userId);

    /** 新增角色菜单关联 */
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);

    /** 删除角色菜单关联 */
    int deleteRoleMenu(@Param("roleId") Long roleId);
}
