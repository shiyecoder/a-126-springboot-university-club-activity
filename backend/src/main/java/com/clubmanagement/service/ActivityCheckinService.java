package com.clubmanagement.service;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.ActivityCheckin;
import com.clubmanagement.entity.ActivityRegistration;
import com.clubmanagement.mapper.ActivityCheckinMapper;
import com.clubmanagement.mapper.ActivityRegistrationMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 活动签到服务类
 */
@Service
public class ActivityCheckinService {

    @Autowired
    private ActivityCheckinMapper checkinMapper;

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    /**
     * 分页查询签到记录
     */
    public PageResult<ActivityCheckin> findList(Integer pageNum, Integer pageSize,
                                                 Long activityId, String userName, Long clubId) {
        PageHelper.startPage(pageNum, pageSize);
        List<ActivityCheckin> list = checkinMapper.findList(activityId, userName, clubId);
        PageInfo<ActivityCheckin> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询用户的签到记录
     */
    public PageResult<ActivityCheckin> findByUserId(Integer pageNum, Integer pageSize, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<ActivityCheckin> list = checkinMapper.findByUserId(userId);
        PageInfo<ActivityCheckin> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 发起签到（为活动已通过报名的用户创建签到记录）
     */
    public Result<Void> initCheckin(Long activityId, String startTimeStr, String endTimeStr) {
        // 解析签到时间范围
        Date startTime = null;
        Date endTime = null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            if (startTimeStr != null && !startTimeStr.isEmpty()) {
                startTime = sdf.parse(startTimeStr.replace("T", " ").substring(0, Math.min(19, startTimeStr.length())));
            }
            if (endTimeStr != null && !endTimeStr.isEmpty()) {
                endTime = sdf.parse(endTimeStr.replace("T", " ").substring(0, Math.min(19, endTimeStr.length())));
            }
        } catch (Exception e) {
            // 解析失败则不限制时间
        }
        // 获取已通过报名的用户列表
        List<ActivityRegistration> registrations = registrationMapper.findApprovedByActivityId(activityId);
        if (registrations.isEmpty()) {
            return Result.error("该活动暂无已通过的报名记录");
        }
        // 创建签到记录
        List<ActivityCheckin> checkins = new ArrayList<>();
        for (ActivityRegistration reg : registrations) {
            ActivityCheckin checkin = new ActivityCheckin();
            checkin.setActivityId(activityId);
            checkin.setUserId(reg.getUserId());
            checkin.setStartTime(startTime);
            checkin.setEndTime(endTime);
            checkins.add(checkin);
        }
        checkinMapper.batchInsert(checkins);
        return Result.success();
    }

    /**
     * 用户签到
     */
    public Result<Void> doCheckin(Long activityId, Long userId) {
        // 检查是否有签到记录
        ActivityCheckin checkin = checkinMapper.findByActivityAndUser(activityId, userId);
        if (checkin == null) {
            return Result.error("您未被列入该活动的签到名单");
        }
        if (checkin.getStatus() == 1) {
            return Result.error("您已签到，请勿重复签到");
        }
        // 检查签到时间范围
        Date now = new Date();
        if (checkin.getStartTime() != null && now.before(checkin.getStartTime())) {
            return Result.error("签到尚未开始");
        }
        if (checkin.getEndTime() != null && now.after(checkin.getEndTime())) {
            return Result.error("签到已结束");
        }
        checkinMapper.doCheckin(activityId, userId);
        return Result.success();
    }
}
