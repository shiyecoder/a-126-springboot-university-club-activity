package com.clubmanagement.controller;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.Announcement;
import com.clubmanagement.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 公告管理控制器
 */
@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    /**
     * 分页查询公告管理列表（管理端）
     */
    @GetMapping("/list")
    public Result<PageResult<Announcement>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        return Result.success(announcementService.findList(pageNum, pageSize, title, status));
    }

    /**
     * 查询已上架公告列表（前台展示）
     */
    @GetMapping("/published")
    public Result<PageResult<Announcement>> published(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title) {
        return Result.success(announcementService.findPublished(pageNum, pageSize, title));
    }

    /**
     * 根据ID查询公告详情
     */
    @GetMapping("/{id}")
    public Result<Announcement> getById(@PathVariable Long id) {
        return Result.success(announcementService.findById(id));
    }

    /**
     * 新增公告
     */
    @PostMapping
    public Result<Void> add(HttpServletRequest request, @RequestBody Announcement announcement) {
        Long userId = (Long) request.getAttribute("userId");
        announcement.setPublisherId(userId);
        return announcementService.add(announcement);
    }

    /**
     * 更新公告
     */
    @PutMapping
    public Result<Void> update(@RequestBody Announcement announcement) {
        return announcementService.update(announcement);
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return announcementService.delete(id);
    }

    /**
     * 上架/下架公告
     */
    @PutMapping("/status/{id}/{status}")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        return announcementService.updateStatus(id, status);
    }
}
