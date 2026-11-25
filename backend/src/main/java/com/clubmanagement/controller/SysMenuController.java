package com.clubmanagement.controller;

import com.clubmanagement.common.Result;
import com.clubmanagement.entity.SysMenu;
import com.clubmanagement.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 查询所有菜单（树形结构）
     */
    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        return Result.success(sysMenuService.findAll());
    }

    /**
     * 获取当前用户动态菜单
     */
    @GetMapping("/user")
    public Result<List<SysMenu>> getUserMenus(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(sysMenuService.findMenusByUserId(userId));
    }

    /**
     * 根据角色ID查询菜单
     */
    @GetMapping("/role/{roleId}")
    public Result<List<Long>> getMenuIdsByRole(@PathVariable Long roleId) {
        return Result.success(sysMenuService.findMenuIdsByRoleId(roleId));
    }

    /**
     * 新增菜单
     */
    @PostMapping
    public Result<Void> add(@RequestBody SysMenu menu) {
        return sysMenuService.add(menu);
    }

    /**
     * 更新菜单
     */
    @PutMapping
    public Result<Void> update(@RequestBody SysMenu menu) {
        return sysMenuService.update(menu);
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return sysMenuService.delete(id);
    }
}
