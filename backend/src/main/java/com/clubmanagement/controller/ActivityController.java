package com.clubmanagement.controller;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.Activity;
import com.clubmanagement.entity.Club;
import com.clubmanagement.service.ActivityService;
import com.clubmanagement.service.ClubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 活动管理控制器
 */
@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private ClubService clubService;

    /** 获取社团负责人管理的第一个社团ID */
    private Long getLeaderClubId(Long userId) {
        List<Club> clubs = clubService.findByLeaderId(userId);
        return clubs != null && !clubs.isEmpty() ? clubs.get(0).getId() : -1L;
    }

    /**
     * 分页查询活动列表（数据隔离：社团负责人只看本社团）
     */
    @GetMapping("/list")
    public Result<PageResult<Activity>> list(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) Long clubId,
            @RequestParam(required = false) Long typeId,
            @RequestParam(required = false) Integer status) {
        String roleCode = (String) request.getAttribute("roleCode");
        Long userId = (Long) request.getAttribute("userId");
        if ("CLUB_LEADER".equals(roleCode)) {
            clubId = getLeaderClubId(userId);
        }
        return Result.success(activityService.findList(pageNum, pageSize, activityName, clubId, typeId, status, null));
    }

    /**
     * 查询我的活动申请列表（社团负责人）
     */
    @GetMapping("/my")
    public Result<PageResult<Activity>> myActivities(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) Integer status) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(activityService.findList(pageNum, pageSize, activityName, null, null, status, userId));
    }

    /**
     * 查询待审批活动列表（数据隔离：社团负责人只看本社团）
     */
    @GetMapping("/pending")
    public Result<PageResult<Activity>> pendingList(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) Long clubId,
            @RequestParam(required = false) Integer status) {
        String roleCode = (String) request.getAttribute("roleCode");
        Long userId = (Long) request.getAttribute("userId");
        if ("CLUB_LEADER".equals(roleCode)) {
            clubId = getLeaderClubId(userId);
        }
        if (status == null) {
            status = 1;
        }
        return Result.success(activityService.findList(pageNum, pageSize, activityName, clubId, null, status, null));
    }

    /**
     * 根据ID查询活动详情
     */
    @GetMapping("/{id}")
    public Result<Activity> getById(@PathVariable Long id) {
        return Result.success(activityService.findById(id));
    }

    /**
     * 新增活动（社团负责人自动绑定本社团）
     */
    @PostMapping
    public Result<Void> add(HttpServletRequest request, @RequestBody Activity activity) {
        Long userId = (Long) request.getAttribute("userId");
        String roleCode = (String) request.getAttribute("roleCode");
        activity.setApplicantId(userId);
        if ("CLUB_LEADER".equals(roleCode) && activity.getClubId() == null) {
            activity.setClubId(getLeaderClubId(userId));
        }
        return activityService.add(activity);
    }

    /**
     * 更新活动（社团负责人只能改本社团活动）
     */
    @PutMapping
    public Result<Void> update(HttpServletRequest request, @RequestBody Activity activity) {
        String roleCode = (String) request.getAttribute("roleCode");
        Long userId = (Long) request.getAttribute("userId");
        if ("CLUB_LEADER".equals(roleCode)) {
            Activity existing = activityService.findById(activity.getId());
            Long myClubId = getLeaderClubId(userId);
            if (existing == null || !myClubId.equals(existing.getClubId())) {
                return Result.error("无权修改该活动");
            }
        }
        return activityService.update(activity);
    }

    /**
     * 删除活动（社团负责人只能删本社团活动）
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        String roleCode = (String) request.getAttribute("roleCode");
        Long userId = (Long) request.getAttribute("userId");
        if ("CLUB_LEADER".equals(roleCode)) {
            Activity existing = activityService.findById(id);
            Long myClubId = getLeaderClubId(userId);
            if (existing == null || !myClubId.equals(existing.getClubId())) {
                return Result.error("无权删除该活动");
            }
        }
        return activityService.delete(id);
    }

    /**
     * 提交审批
     */
    @PutMapping("/submit/{id}")
    public Result<Void> submit(@PathVariable Long id) {
        return activityService.submit(id);
    }

    /**
     * 审批通过
     */
    @PutMapping("/approve")
    public Result<Void> approve(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long approverId = (Long) request.getAttribute("userId");
        Long id = Long.valueOf(params.get("id").toString());
        String comment = params.get("comment") != null ? params.get("comment").toString() : "";
        return activityService.approve(id, approverId, comment);
    }

    /**
     * 审批驳回
     */
    @PutMapping("/reject")
    public Result<Void> reject(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long approverId = (Long) request.getAttribute("userId");
        Long id = Long.valueOf(params.get("id").toString());
        String comment = params.get("comment") != null ? params.get("comment").toString() : "";
        return activityService.reject(id, approverId, comment);
    }

    /**
     * 取消活动
     */
    @PutMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        return activityService.cancel(id);
    }

    /**
     * 查询可报名活动列表（学生）
     */
    @GetMapping("/available")
    public Result<PageResult<Activity>> available(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) Long typeId) {
        return Result.success(activityService.findAvailable(pageNum, pageSize, activityName, typeId));
    }

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.success(activityService.getDashboardStats());
    }
}
