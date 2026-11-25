package com.clubmanagement.mapper;

import com.clubmanagement.entity.Announcement;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 公告Mapper接口
 */
public interface AnnouncementMapper {

    /** 分页查询公告管理列表 */
    List<Announcement> findList(@Param("title") String title,
                                @Param("status") Integer status);

    /** 查询已上架的公告列表 */
    List<Announcement> findPublished(@Param("title") String title);

    /** 根据ID查询公告 */
    Announcement findById(@Param("id") Long id);

    /** 新增公告 */
    int insert(Announcement announcement);

    /** 更新公告 */
    int update(Announcement announcement);

    /** 逻辑删除公告 */
    int deleteById(@Param("id") Long id);

    /** 更新公告状态（上架/下架） */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
