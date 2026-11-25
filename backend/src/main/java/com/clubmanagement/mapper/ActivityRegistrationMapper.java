package com.clubmanagement.mapper;

import com.clubmanagement.entity.ActivityRegistration;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 活动报名Mapper接口
 */
public interface ActivityRegistrationMapper {

    /** 查询活动报名列表 */
    List<ActivityRegistration> findList(@Param("activityId") Long activityId,
                                        @Param("activityName") String activityName,
                                        @Param("userName") String userName,
                                        @Param("status") Integer status,
                                        @Param("clubId") Long clubId);

    /** 查询用户的报名记录 */
    List<ActivityRegistration> findByUserId(@Param("userId") Long userId,
                                            @Param("activityName") String activityName);

    /** 新增报名记录 */
    int insert(ActivityRegistration registration);

    /** 更新报名状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 取消报名 */
    int cancel(@Param("activityId") Long activityId, @Param("userId") Long userId);

    /** 查询用户是否已报名某活动 */
    ActivityRegistration findByActivityAndUser(@Param("activityId") Long activityId,
                                               @Param("userId") Long userId);

    /** 统计活动报名人数 */
    int countByActivityId(@Param("activityId") Long activityId);

    /** 查询活动已通过的报名列表（用于导出） */
    List<ActivityRegistration> findApprovedByActivityId(@Param("activityId") Long activityId);
}
