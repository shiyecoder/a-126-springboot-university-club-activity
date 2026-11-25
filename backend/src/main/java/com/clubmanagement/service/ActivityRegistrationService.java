package com.clubmanagement.service;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.ActivityRegistration;
import com.clubmanagement.mapper.ActivityRegistrationMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 活动报名服务类
 */
@Service
public class ActivityRegistrationService {

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    /**
     * 分页查询报名列表
     */
    public PageResult<ActivityRegistration> findList(Integer pageNum, Integer pageSize,
                                                      Long activityId, String activityName, String userName,
                                                      Integer status, Long clubId) {
        PageHelper.startPage(pageNum, pageSize);
        List<ActivityRegistration> list = registrationMapper.findList(activityId, activityName, userName, status, clubId);
        PageInfo<ActivityRegistration> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询用户的报名记录
     */
    public PageResult<ActivityRegistration> findByUserId(Integer pageNum, Integer pageSize,
                                                          Long userId, String activityName) {
        PageHelper.startPage(pageNum, pageSize);
        List<ActivityRegistration> list = registrationMapper.findByUserId(userId, activityName);
        PageInfo<ActivityRegistration> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 学生报名参加活动
     */
    public Result<Void> register(Long activityId, Long userId) {
        // 检查是否已报名
        ActivityRegistration existing = registrationMapper.findByActivityAndUser(activityId, userId);
        if (existing != null && existing.getStatus() != 3) {
            return Result.error("您已报名该活动");
        }
        // 如果是取消后重新报名
        if (existing != null && existing.getStatus() == 3) {
            registrationMapper.updateStatus(existing.getId(), 0);
            return Result.success();
        }
        ActivityRegistration registration = new ActivityRegistration();
        registration.setActivityId(activityId);
        registration.setUserId(userId);
        registration.setStatus(0); // 待审核
        registrationMapper.insert(registration);
        return Result.success();
    }

    /**
     * 取消报名
     */
    public Result<Void> cancel(Long activityId, Long userId) {
        registrationMapper.cancel(activityId, userId);
        return Result.success();
    }

    /**
     * 审核报名（通过/拒绝）
     */
    public Result<Void> audit(Long id, Integer status) {
        registrationMapper.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 查询活动已通过的报名列表（用于导出和签到）
     */
    public List<ActivityRegistration> findApprovedByActivityId(Long activityId) {
        return registrationMapper.findApprovedByActivityId(activityId);
    }
}
