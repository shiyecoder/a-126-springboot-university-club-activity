package com.clubmanagement.controller;

import com.clubmanagement.common.Result;
import com.clubmanagement.entity.SysRole;
import com.clubmanagement.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 查询所有角色
     */
    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        return Result.success(sysRoleService.findAll());
    }

    /**
     * 根据ID查询角色
     */
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        return Result.success(sysRoleService.findById(id));
    }

    /**
     * 新增角色
     */
    @PostMapping
    public Result<Void> add(@RequestBody SysRole role) {
        return sysRoleService.add(role);
    }

    /**
     * 更新角色
     */
    @PutMapping
    public Result<Void> update(@RequestBody SysRole role) {
        return sysRoleService.update(role);
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return sysRoleService.delete(id);
    }

    /**
     * 为角色分配菜单
     */
    @PostMapping("/assignMenus")
    public Result<Void> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        @SuppressWarnings("unchecked")
        List<Integer> menuIdInts = (List<Integer>) params.get("menuIds");
        List<Long> menuIds = new java.util.ArrayList<>();
        if (menuIdInts != null) {
            for (Integer mid : menuIdInts) {
                menuIds.add(mid.longValue());
            }
        }
        return sysRoleService.assignMenus(roleId, menuIds);
    }
}
