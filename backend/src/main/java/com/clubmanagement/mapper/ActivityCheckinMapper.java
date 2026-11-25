package com.clubmanagement.mapper;

import com.clubmanagement.entity.ActivityCheckin;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 活动签到Mapper接口
 */
public interface ActivityCheckinMapper {

    /** 查询活动签到列表 */
    List<ActivityCheckin> findList(@Param("activityId") Long activityId,
                                   @Param("userName") String userName,
                                   @Param("clubId") Long clubId);

    /** 查询用户的签到记录 */
    List<ActivityCheckin> findByUserId(@Param("userId") Long userId);

    /** 新增签到记录（批量，为已报名通过的用户创建签到记录） */
    int insert(ActivityCheckin checkin);

    /** 用户签到 */
    int doCheckin(@Param("activityId") Long activityId, @Param("userId") Long userId);

    /** 查询用户某活动签到记录 */
    ActivityCheckin findByActivityAndUser(@Param("activityId") Long activityId,
                                          @Param("userId") Long userId);

    /** 批量新增签到记录 */
    int batchInsert(@Param("list") List<ActivityCheckin> list);
}
