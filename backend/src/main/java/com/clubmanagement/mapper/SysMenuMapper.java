package com.clubmanagement.mapper;

import com.clubmanagement.entity.SysMenu;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 菜单Mapper接口
 */
public interface SysMenuMapper {

    /** 查询所有菜单 */
    List<SysMenu> findAll();

    /** 根据角色ID查询菜单 */
    List<SysMenu> findByRoleId(@Param("roleId") Long roleId);

    /** 根据ID查询菜单 */
    SysMenu findById(@Param("id") Long id);

    /** 新增菜单 */
    int insert(SysMenu menu);

    /** 更新菜单 */
    int update(SysMenu menu);

    /** 删除菜单 */
    int deleteById(@Param("id") Long id);

    /** 查询角色已分配的菜单ID列表 */
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);
}
