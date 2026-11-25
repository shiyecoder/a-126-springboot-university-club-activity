package com.clubmanagement.service;

import com.clubmanagement.common.Result;
import com.clubmanagement.entity.SysMenu;
import com.clubmanagement.mapper.SysMenuMapper;
import com.clubmanagement.mapper.SysRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务类
 */
@Service
public class SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    /**
     * 查询所有菜单（树形结构）
     */
    public List<SysMenu> findAll() {
        List<SysMenu> allMenus = sysMenuMapper.findAll();
        return buildTree(allMenus, 0L);
    }

    /**
     * 根据角色ID查询菜单（树形结构）
     */
    public List<SysMenu> findByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.findByRoleId(roleId);
        return buildTree(menus, 0L);
    }

    /**
     * 根据用户角色获取动态菜单
     * @param userId 用户ID
     */
    public List<SysMenu> findMenusByUserId(Long userId) {
        // 先获取用户角色
        com.clubmanagement.entity.SysRole role = sysRoleMapper.findByUserId(userId);
        if (role == null) {
            return new ArrayList<>();
        }
        // 获取角色对应的菜单
        List<SysMenu> menus = sysMenuMapper.findByRoleId(role.getId());
        return buildTree(menus, 0L);
    }

    /**
     * 新增菜单
     */
    public Result<Void> add(SysMenu menu) {
        sysMenuMapper.insert(menu);
        return Result.success();
    }

    /**
     * 更新菜单
     */
    public Result<Void> update(SysMenu menu) {
        sysMenuMapper.update(menu);
        return Result.success();
    }

    /**
     * 删除菜单
     */
    public Result<Void> delete(Long id) {
        sysMenuMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 查询角色已分配的菜单ID列表
     */
    public List<Long> findMenuIdsByRoleId(Long roleId) {
        return sysMenuMapper.findMenuIdsByRoleId(roleId);
    }

    /**
     * 构建菜单树形结构
     * @param menus 所有菜单列表
     * @param parentId 父菜单ID
     * @return 树形菜单列表
     */
    private List<SysMenu> buildTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(menu -> menu.getParentId().equals(parentId))
                .map(menu -> {
                    menu.setChildren(buildTree(menus, menu.getId()));
                    return menu;
                })
                .collect(Collectors.toList());
    }
}
