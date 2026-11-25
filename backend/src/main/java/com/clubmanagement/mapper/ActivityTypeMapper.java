package com.clubmanagement.mapper;

import com.clubmanagement.entity.ActivityType;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 活动类型Mapper接口
 */
public interface ActivityTypeMapper {

    /** 查询所有活动类型 */
    List<ActivityType> findAll();

    /** 根据ID查询 */
    ActivityType findById(@Param("id") Long id);

    /** 新增活动类型 */
    int insert(ActivityType activityType);

    /** 更新活动类型 */
    int update(ActivityType activityType);

    /** 删除活动类型 */
    int deleteById(@Param("id") Long id);
}
