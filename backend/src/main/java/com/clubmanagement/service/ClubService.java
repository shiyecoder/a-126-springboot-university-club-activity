package com.clubmanagement.service;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.Club;
import com.clubmanagement.mapper.ClubMapper;
import com.clubmanagement.mapper.ClubMemberMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 社团服务类
 */
@Service
public class ClubService {

    @Autowired
    private ClubMapper clubMapper;

    @Autowired
    private ClubMemberMapper clubMemberMapper;

    /**
     * 分页查询社团列表
     */
    public PageResult<Club> findList(Integer pageNum, Integer pageSize,
                                      String clubName, String clubType, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Club> list = clubMapper.findList(clubName, clubType, status);
        PageInfo<Club> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询社团
     */
    public Club findById(Long id) {
        return clubMapper.findById(id);
    }

    /**
     * 新增社团
     */
    public Result<Void> add(Club club) {
        if (club.getMemberCount() == null) {
            club.setMemberCount(0);
        }
        if (club.getStatus() == null) {
            club.setStatus(1);
        }
        clubMapper.insert(club);
        return Result.success();
    }

    /**
     * 更新社团
     */
    public Result<Void> update(Club club) {
        clubMapper.update(club);
        return Result.success();
    }

    /**
     * 删除社团
     */
    public Result<Void> delete(Long id) {
        clubMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 根据负责人ID查询社团列表
     */
    public List<Club> findByLeaderId(Long leaderId) {
        return clubMapper.findByLeaderId(leaderId);
    }

    /**
     * 查询所有社团（下拉选择用）
     */
    public List<Club> findAllActive() {
        return clubMapper.findAllActive();
    }

    /**
     * 各社团活动数量统计
     */
    public List<Map<String, Object>> countActivityByClub() {
        return clubMapper.countActivityByClub();
    }

    /**
     * 各社团成员数量统计
     */
    public List<Map<String, Object>> countMemberByClub() {
        return clubMapper.countMemberByClub();
    }
}
