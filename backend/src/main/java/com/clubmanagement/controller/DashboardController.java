package com.clubmanagement.controller;

import com.clubmanagement.common.Result;
import com.clubmanagement.service.ActivityService;
import com.clubmanagement.service.ClubService;
import com.clubmanagement.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据统计仪表盘控制器
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private ClubService clubService;

    @Autowired
    private SysUserService sysUserService;

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("activityByMonth", activityService.countByMonth());
        data.put("activityByType", activityService.countByType());
        data.put("activityByStatus", activityService.countByStatus());
        data.put("participantsByMonth", activityService.countParticipantsByMonth());
        data.put("activityByClub", clubService.countActivityByClub());
        data.put("memberByClub", clubService.countMemberByClub());
        data.put("summary", activityService.getDashboardStats());
        data.put("totalClubs", clubService.findAllActive().size());
        data.put("totalStudents", sysUserService.countStudents());
        return Result.success(data);
    }
}
