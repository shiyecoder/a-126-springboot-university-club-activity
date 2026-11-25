package com.clubmanagement.service;

import com.clubmanagement.common.Result;
import com.clubmanagement.entity.SysRole;
import com.clubmanagement.mapper.SysMenuMapper;
import com.clubmanagement.mapper.SysRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色服务类
 */
@Service
public class SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysMenuMapper sysMenuMapper;

    /**
     * 查询所有角色
     */
    public List<SysRole> findAll() {
        List<SysRole> roles = sysRoleMapper.findAll();
        // 为每个角色加载已分配的菜单ID
        roles.forEach(role -> {
            List<Long> menuIds = sysMenuMapper.findMenuIdsByRoleId(role.getId());
            role.setMenuIds(menuIds);
        });
        return roles;
    }

    /**
     * 根据ID查询角色
     */
    public SysRole findById(Long id) {
        SysRole role = sysRoleMapper.findById(id);
        if (role != null) {
            List<Long> menuIds = sysMenuMapper.findMenuIdsByRoleId(id);
            role.setMenuIds(menuIds);
        }
        return role;
    }

    /**
     * 新增角色
     */
    public Result<Void> add(SysRole role) {
        sysRoleMapper.insert(role);
        return Result.success();
    }

    /**
     * 更新角色
     */
    public Result<Void> update(SysRole role) {
        sysRoleMapper.update(role);
        return Result.success();
    }

    /**
     * 删除角色
     */
    @Transactional
    public Result<Void> delete(Long id) {
        sysRoleMapper.deleteRoleMenu(id);
        sysRoleMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 为角色分配菜单
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     */
    @Transactional
    public Result<Void> assignMenus(Long roleId, List<Long> menuIds) {
        // 删除原有的角色菜单关联
        sysRoleMapper.deleteRoleMenu(roleId);
        // 新增角色菜单关联
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                sysRoleMapper.insertRoleMenu(roleId, menuId);
            }
        }
        return Result.success();
    }
}
