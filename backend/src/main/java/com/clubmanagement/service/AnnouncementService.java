package com.clubmanagement.service;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.Announcement;
import com.clubmanagement.mapper.AnnouncementMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告服务类
 */
@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    /**
     * 分页查询公告管理列表
     */
    public PageResult<Announcement> findList(Integer pageNum, Integer pageSize,
                                              String title, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Announcement> list = announcementMapper.findList(title, status);
        PageInfo<Announcement> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询已上架公告列表（前台展示）
     */
    public PageResult<Announcement> findPublished(Integer pageNum, Integer pageSize, String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<Announcement> list = announcementMapper.findPublished(title);
        PageInfo<Announcement> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询公告
     */
    public Announcement findById(Long id) {
        return announcementMapper.findById(id);
    }

    /**
     * 新增公告
     */
    public Result<Void> add(Announcement announcement) {
        if (announcement.getStatus() == null) {
            announcement.setStatus(1);
        }
        announcementMapper.insert(announcement);
        return Result.success();
    }

    /**
     * 更新公告
     */
    public Result<Void> update(Announcement announcement) {
        announcementMapper.update(announcement);
        return Result.success();
    }

    /**
     * 删除公告
     */
    public Result<Void> delete(Long id) {
        announcementMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 上架/下架公告
     */
    public Result<Void> updateStatus(Long id, Integer status) {
        announcementMapper.updateStatus(id, status);
        return Result.success();
    }
}
