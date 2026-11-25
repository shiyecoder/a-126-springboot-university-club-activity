package com.clubmanagement.service;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.ClubMember;
import com.clubmanagement.mapper.ClubMapper;
import com.clubmanagement.mapper.ClubMemberMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 社团成员服务类
 */
@Service
public class ClubMemberService {

    @Autowired
    private ClubMemberMapper clubMemberMapper;

    @Autowired
    private ClubMapper clubMapper;

    /**
     * 分页查询社团成员列表
     */
    public PageResult<ClubMember> findList(Integer pageNum, Integer pageSize,
                                            Long clubId, String userName, String studentNo, String memberRole) {
        PageHelper.startPage(pageNum, pageSize);
        List<ClubMember> list = clubMemberMapper.findList(clubId, userName, studentNo, memberRole);
        PageInfo<ClubMember> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 添加社团成员
     */
    @Transactional
    public Result<Void> add(ClubMember member) {
        if (member.getJoinTime() == null) {
            member.setJoinTime(new Date());
        }
        if (member.getMemberRole() == null || member.getMemberRole().isEmpty()) {
            member.setMemberRole("普通成员");
        }
        clubMemberMapper.insert(member);
        // 更新社团成员数量
        int count = clubMemberMapper.countByClubId(member.getClubId());
        clubMapper.updateMemberCount(member.getClubId(), count);
        return Result.success();
    }

    /**
     * 移除社团成员
     */
    @Transactional
    public Result<Void> remove(Long id, Long clubId) {
        clubMemberMapper.deleteById(id);
        // 更新社团成员数量
        int count = clubMemberMapper.countByClubId(clubId);
        clubMapper.updateMemberCount(clubId, count);
        return Result.success();
    }

    /**
     * 修改成员角色
     */
    public Result<Void> updateRole(Long id, String memberRole) {
        clubMemberMapper.updateRole(id, memberRole);
        return Result.success();
    }
}
