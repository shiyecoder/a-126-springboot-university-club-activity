package com.clubmanagement.controller;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.Club;
import com.clubmanagement.entity.ClubMember;
import com.clubmanagement.service.ClubMemberService;
import com.clubmanagement.service.ClubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 社团成员管理控制器
 */
@RestController
@RequestMapping("/api/club-member")
public class ClubMemberController {

    @Autowired
    private ClubMemberService clubMemberService;

    @Autowired
    private ClubService clubService;

    private Long getLeaderClubId(Long userId) {
        List<Club> clubs = clubService.findByLeaderId(userId);
        return clubs != null && !clubs.isEmpty() ? clubs.get(0).getId() : -1L;
    }

    /**
     * 分页查询成员列表（数据隔离：社团负责人只看本社团成员）
     */
    @GetMapping("/list")
    public Result<PageResult<ClubMember>> list(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long clubId,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String memberRole) {
        String roleCode = (String) request.getAttribute("roleCode");
        Long userId = (Long) request.getAttribute("userId");
        if ("CLUB_LEADER".equals(roleCode)) {
            clubId = getLeaderClubId(userId);
        }
        return Result.success(clubMemberService.findList(pageNum, pageSize, clubId, userName, studentNo, memberRole));
    }

    /**
     * 添加成员
     */
    @PostMapping
    public Result<Void> add(@RequestBody ClubMember member) {
        return clubMemberService.add(member);
    }

    /**
     * 移除成员
     */
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id, @RequestParam Long clubId) {
        return clubMemberService.remove(id, clubId);
    }

    /**
     * 修改成员角色
     */
    @PutMapping("/role")
    public Result<Void> updateRole(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String memberRole = params.get("memberRole").toString();
        return clubMemberService.updateRole(id, memberRole);
    }
}
