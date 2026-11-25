package com.clubmanagement.service;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.Activity;
import com.clubmanagement.mapper.ActivityMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 活动服务类
 */
@Service
public class ActivityService {

    @Autowired
    private ActivityMapper activityMapper;

    /**
     * 分页查询活动列表
     */
    public PageResult<Activity> findList(Integer pageNum, Integer pageSize,
                                          String activityName, Long clubId, Long typeId,
                                          Integer status, Long applicantId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Activity> list = activityMapper.findList(activityName, clubId, typeId, status, applicantId);
        PageInfo<Activity> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询活动
     */
    public Activity findById(Long id) {
        return activityMapper.findById(id);
    }

    /**
     * 新增活动（保存草稿或提交审批）
     */
    public Result<Void> add(Activity activity) {
        activityMapper.insert(activity);
        return Result.success();
    }

    /**
     * 更新活动
     */
    public Result<Void> update(Activity activity) {
        activityMapper.update(activity);
        return Result.success();
    }

    /**
     * 删除活动
     */
    public Result<Void> delete(Long id) {
        activityMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 提交审批
     */
    public Result<Void> submit(Long id) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setStatus(1); // 待审批
        activityMapper.update(activity);
        return Result.success();
    }

    /**
     * 审批通过
     */
    public Result<Void> approve(Long id, Long approverId, String comment) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setStatus(2); // 已通过
        activity.setApproverId(approverId);
        activity.setApprovalComment(comment);
        activity.setApprovalTime(new Date());
        activityMapper.update(activity);
        return Result.success();
    }

    /**
     * 审批驳回
     */
    public Result<Void> reject(Long id, Long approverId, String comment) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setStatus(3); // 已驳回
        activity.setApproverId(approverId);
        activity.setApprovalComment(comment);
        activity.setApprovalTime(new Date());
        activityMapper.update(activity);
        return Result.success();
    }

    /**
     * 取消活动
     */
    public Result<Void> cancel(Long id) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setStatus(6); // 已取消
        activityMapper.update(activity);
        return Result.success();
    }

    /**
     * 查询可报名活动
     */
    public PageResult<Activity> findAvailable(Integer pageNum, Integer pageSize,
                                               String activityName, Long typeId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Activity> list = activityMapper.findAvailable(activityName, typeId);
        PageInfo<Activity> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 获取仪表盘统计数据
     */
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalActivities", activityMapper.countTotal());
        stats.put("thisMonthActivities", activityMapper.countThisMonth());
        stats.put("activityByMonth", activityMapper.countByMonth());
        stats.put("activityByType", activityMapper.countByType());
        stats.put("activityByStatus", activityMapper.countByStatus());
        stats.put("participantsByMonth", activityMapper.countParticipantsByMonth());
        return stats;
    }

    public List<Map<String, Object>> countByMonth() {
        return activityMapper.countByMonth();
    }

    public List<Map<String, Object>> countByType() {
        return activityMapper.countByType();
    }

    public List<Map<String, Object>> countByStatus() {
        return activityMapper.countByStatus();
    }

    public List<Map<String, Object>> countParticipantsByMonth() {
        return activityMapper.countParticipantsByMonth();
    }
}
