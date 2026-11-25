package com.clubmanagement.service;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.ActivityType;
import com.clubmanagement.mapper.ActivityTypeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 活动类型服务类
 */
@Service
public class ActivityTypeService {

    @Autowired
    private ActivityTypeMapper activityTypeMapper;

    /**
     * 分页查询活动类型列表
     */
    public PageResult<ActivityType> findList(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ActivityType> list = activityTypeMapper.findAll();
        PageInfo<ActivityType> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询所有活动类型（下拉选择用）
     */
    public List<ActivityType> findAll() {
        return activityTypeMapper.findAll();
    }

    /**
     * 新增活动类型
     */
    public Result<Void> add(ActivityType activityType) {
        activityTypeMapper.insert(activityType);
        return Result.success();
    }

    /**
     * 更新活动类型
     */
    public Result<Void> update(ActivityType activityType) {
        activityTypeMapper.update(activityType);
        return Result.success();
    }

    /**
     * 删除活动类型
     */
    public Result<Void> delete(Long id) {
        activityTypeMapper.deleteById(id);
        return Result.success();
    }
}
