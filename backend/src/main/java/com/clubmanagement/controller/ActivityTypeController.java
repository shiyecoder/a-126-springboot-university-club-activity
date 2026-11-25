package com.clubmanagement.controller;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.ActivityType;
import com.clubmanagement.service.ActivityTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 活动类型管理控制器
 */
@RestController
@RequestMapping("/api/activity-type")
public class ActivityTypeController {

    @Autowired
    private ActivityTypeService activityTypeService;

    /**
     * 分页查询活动类型列表
     */
    @GetMapping("/list")
    public Result<PageResult<ActivityType>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(activityTypeService.findList(pageNum, pageSize));
    }

    /**
     * 查询所有活动类型（下拉选择用）
     */
    @GetMapping("/all")
    public Result<List<ActivityType>> all() {
        return Result.success(activityTypeService.findAll());
    }

    /**
     * 新增活动类型
     */
    @PostMapping
    public Result<Void> add(@RequestBody ActivityType activityType) {
        return activityTypeService.add(activityType);
    }

    /**
     * 更新活动类型
     */
    @PutMapping
    public Result<Void> update(@RequestBody ActivityType activityType) {
        return activityTypeService.update(activityType);
    }

    /**
     * 删除活动类型
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return activityTypeService.delete(id);
    }
}
