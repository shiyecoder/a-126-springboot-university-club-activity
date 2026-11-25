package com.clubmanagement.controller;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.ActivityRegistration;
import com.clubmanagement.entity.Club;
import com.clubmanagement.service.ActivityRegistrationService;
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
 * 活动报名控制器
 */
@RestController
@RequestMapping("/api/registration")
public class ActivityRegistrationController {

    @Autowired
    private ActivityRegistrationService registrationService;

    @Autowired
    private ClubService clubService;

    private Long getLeaderClubId(Long userId) {
        List<Club> clubs = clubService.findByLeaderId(userId);
        return clubs != null && !clubs.isEmpty() ? clubs.get(0).getId() : -1L;
    }

    /**
     * 分页查询报名列表（数据隔离：社团负责人只看本社团）
     */
    @GetMapping("/list")
    public Result<PageResult<ActivityRegistration>> list(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long clubId) {
        String roleCode = (String) request.getAttribute("roleCode");
        Long userId = (Long) request.getAttribute("userId");
        if ("CLUB_LEADER".equals(roleCode)) {
            clubId = getLeaderClubId(userId);
        }
        return Result.success(registrationService.findList(pageNum, pageSize, activityId, activityName, userName, status, clubId));
    }

    /**
     * 查询我的报名记录
     */
    @GetMapping("/my")
    public Result<PageResult<ActivityRegistration>> myRegistrations(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String activityName) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(registrationService.findByUserId(pageNum, pageSize, userId, activityName));
    }

    /**
     * 报名参加活动
     */
    @PostMapping("/register")
    public Result<Void> register(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long activityId = Long.valueOf(params.get("activityId").toString());
        return registrationService.register(activityId, userId);
    }

    /**
     * 取消报名
     */
    @PutMapping("/cancel")
    public Result<Void> cancel(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long activityId = Long.valueOf(params.get("activityId").toString());
        return registrationService.cancel(activityId, userId);
    }

    /**
     * 审核报名（通过/拒绝）
     */
    @PutMapping("/audit")
    public Result<Void> audit(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        return registrationService.audit(id, status);
    }

    /**
     * 导出报名名单
     */
    @GetMapping("/export")
    public void export(HttpServletResponse response,
                       @RequestParam(required = false) Long activityId) throws Exception {
        List<ActivityRegistration> list = registrationService.findList(1, 10000, activityId, null, null, null, null).getList();
        String[] headers = {"活动名称", "报名人", "学号", "报名时间", "状态"};
        List<String[]> data = new ArrayList<>();
        String[] statusArr = {"待审核", "已通过", "已拒绝", "已取消"};
        for (ActivityRegistration r : list) {
            data.add(new String[]{
                r.getActivityName(), r.getUserName(), r.getStudentNo() != null ? r.getStudentNo() : "",
                ExcelUtils.formatDate(r.getCreateTime()),
                r.getStatus() != null && r.getStatus() < statusArr.length ? statusArr[r.getStatus()] : ""
            });
        }
        ExcelUtils.export(response, "报名名单", headers, data);
    }
}
