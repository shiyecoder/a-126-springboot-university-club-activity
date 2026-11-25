package com.clubmanagement.controller;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.ActivityCheckin;
import com.clubmanagement.entity.Club;
import com.clubmanagement.service.ActivityCheckinService;
import com.clubmanagement.service.ClubService;
import com.clubmanagement.utils.ExcelUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 活动签到控制器
 */
@RestController
@RequestMapping("/api/checkin")
public class ActivityCheckinController {

    @Autowired
    private ActivityCheckinService checkinService;

    @Autowired
    private ClubService clubService;

    private Long getLeaderClubId(Long userId) {
        List<Club> clubs = clubService.findByLeaderId(userId);
        return clubs != null && !clubs.isEmpty() ? clubs.get(0).getId() : -1L;
    }

    /**
     * 分页查询签到记录列表（数据隔离：社团负责人只看本社团）
     */
    @GetMapping("/list")
    public Result<PageResult<ActivityCheckin>> list(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) String userName) {
        String roleCode = (String) request.getAttribute("roleCode");
        Long userId = (Long) request.getAttribute("userId");
        Long clubId = null;
        if ("CLUB_LEADER".equals(roleCode)) {
            clubId = getLeaderClubId(userId);
        }
        return Result.success(checkinService.findList(pageNum, pageSize, activityId, userName, clubId));
    }

    /**
     * 查询我的签到记录
     */
    @GetMapping("/my")
    public Result<PageResult<ActivityCheckin>> myCheckins(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(checkinService.findByUserId(pageNum, pageSize, userId));
    }

    /**
     * 发起签到（为活动创建签到记录）
     */
    @PostMapping("/init")
    public Result<Void> initCheckin(@RequestBody Map<String, Object> params) {
        Long activityId = Long.valueOf(params.get("activityId").toString());
        String startTime = params.get("startTime") != null ? params.get("startTime").toString() : null;
        String endTime = params.get("endTime") != null ? params.get("endTime").toString() : null;
        return checkinService.initCheckin(activityId, startTime, endTime);
    }

    /**
     * 用户签到
     */
    @PostMapping("/do")
    public Result<Void> doCheckin(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long activityId = Long.valueOf(params.get("activityId").toString());
        return checkinService.doCheckin(activityId, userId);
    }

    /**
     * 导出签到记录
     */
    @GetMapping("/export")
    public void export(HttpServletRequest request, HttpServletResponse response,
                       @RequestParam(required = false) Long activityId) throws Exception {
        String roleCode = (String) request.getAttribute("roleCode");
        Long userId = (Long) request.getAttribute("userId");
        Long clubId = null;
        if ("CLUB_LEADER".equals(roleCode)) {
            clubId = getLeaderClubId(userId);
        }
        List<ActivityCheckin> list = checkinService.findList(1, 10000, activityId, null, clubId).getList();
        String[] headers = {"活动名称", "姓名", "学号", "签到状态", "签到时间"};
        List<String[]> data = new ArrayList<>();
        for (ActivityCheckin c : list) {
            data.add(new String[]{
                c.getActivityName(), c.getUserName(), c.getStudentNo() != null ? c.getStudentNo() : "",
                c.getStatus() != null && c.getStatus() == 1 ? "已签到" : "未签到",
                ExcelUtils.formatDate(c.getCheckinTime())
            });
        }
        ExcelUtils.export(response, "签到记录", headers, data);
    }
}
