package com.clubmanagement.controller;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.Club;
import com.clubmanagement.service.ClubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 社团管理控制器
 */
@RestController
@RequestMapping("/api/club")
public class ClubController {

    @Autowired
    private ClubService clubService;

    private Long getLeaderClubId(Long userId) {
        List<Club> clubs = clubService.findByLeaderId(userId);
        return clubs != null && !clubs.isEmpty() ? clubs.get(0).getId() : -1L;
    }

    /**
     * 分页查询社团列表（数据隔离：社团负责人只看本社团）
     */
    @GetMapping("/list")
    public Result<PageResult<Club>> list(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String clubName,
            @RequestParam(required = false) String clubType,
            @RequestParam(required = false) Integer status) {
        String roleCode = (String) request.getAttribute("roleCode");
        Long userId = (Long) request.getAttribute("userId");
        if ("CLUB_LEADER".equals(roleCode)) {
            List<Club> myClubs = clubService.findByLeaderId(userId);
            return Result.success(new PageResult<>((long) myClubs.size(), myClubs));
        }
        return Result.success(clubService.findList(pageNum, pageSize, clubName, clubType, status));
    }

    /**
     * 根据ID查询社团
     */
    @GetMapping("/{id}")
    public Result<Club> getById(@PathVariable Long id) {
        return Result.success(clubService.findById(id));
    }

    /**
     * 新增社团
     */
    @PostMapping
    public Result<Void> add(@RequestBody Club club) {
        return clubService.add(club);
    }

    /**
     * 更新社团（社团负责人只能改自己的社团）
     */
    @PutMapping
    public Result<Void> update(HttpServletRequest request, @RequestBody Club club) {
        String roleCode = (String) request.getAttribute("roleCode");
        Long userId = (Long) request.getAttribute("userId");
        if ("CLUB_LEADER".equals(roleCode)) {
            Long myClubId = getLeaderClubId(userId);
            if (!myClubId.equals(club.getId())) {
                return Result.error("无权修改该社团");
            }
        }
        return clubService.update(club);
    }

    /**
     * 删除社团
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        String roleCode = (String) request.getAttribute("roleCode");
        Long userId = (Long) request.getAttribute("userId");
        if ("CLUB_LEADER".equals(roleCode)) {
            Long myClubId = getLeaderClubId(userId);
            if (!myClubId.equals(id)) {
                return Result.error("无权删除该社团");
            }
        }
        return clubService.delete(id);
    }

    /**
     * 根据当前用户（社团负责人）查询其管理的社团
     */
    @GetMapping("/my")
    public Result<List<Club>> myClubs(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(clubService.findByLeaderId(userId));
    }

    /**
     * 查询所有正常状态的社团（下拉选择用）
     */
    @GetMapping("/all")
    public Result<List<Club>> allActive() {
        return Result.success(clubService.findAllActive());
    }

    /**
     * 各社团活动数量统计
     */
    @GetMapping("/stats/activity")
    public Result<List<Map<String, Object>>> countActivityByClub() {
        return Result.success(clubService.countActivityByClub());
    }

    /**
     * 各社团成员数量统计
     */
    @GetMapping("/stats/member")
    public Result<List<Map<String, Object>>> countMemberByClub() {
        return Result.success(clubService.countMemberByClub());
    }
}
