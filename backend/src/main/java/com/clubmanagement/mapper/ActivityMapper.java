package com.clubmanagement.mapper;

import com.clubmanagement.entity.Activity;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 活动Mapper接口
 */
public interface ActivityMapper {

    /** 分页查询活动列表 */
    List<Activity> findList(@Param("activityName") String activityName,
                            @Param("clubId") Long clubId,
                            @Param("typeId") Long typeId,
                            @Param("status") Integer status,
                            @Param("applicantId") Long applicantId);

    /** 根据ID查询活动 */
    Activity findById(@Param("id") Long id);

    /** 新增活动 */
    int insert(Activity activity);

    /** 更新活动 */
    int update(Activity activity);

    /** 逻辑删除活动 */
    int deleteById(@Param("id") Long id);

    /** 查询可报名活动（状态为已通过或进行中） */
    List<Activity> findAvailable(@Param("activityName") String activityName,
                                 @Param("typeId") Long typeId);

    /** 统计活动总数 */
    int countTotal();

    /** 统计本月活动数 */
    int countThisMonth();

    /** 近12个月活动数量趋势 */
    List<Map<String, Object>> countByMonth();

    /** 活动类型分布统计 */
    List<Map<String, Object>> countByType();

    /** 活动状态分布统计 */
    List<Map<String, Object>> countByStatus();

    /** 近12个月参与人次趋势 */
    List<Map<String, Object>> countParticipantsByMonth();

    // ===== 数据分析查询 =====

    /** 按社团维度参与率分析 */
    List<Map<String, Object>> analysisParticipationByClub();

    /** 按活动类型参与率分析 */
    List<Map<String, Object>> analysisParticipationByType();

    /** 按月份统计报名数和签到数(签到率趋势) */
    List<Map<String, Object>> analysisMonthlyRegAndCheckin();

    /** 学生参与频次排名TOP20 */
    List<Map<String, Object>> analysisStudentRanking();

    /** 按专业统计参与频次 */
    List<Map<String, Object>> analysisByMajor();

    /** 按年级统计参与频次 */
    List<Map<String, Object>> analysisByGrade();

    /** 按举办时间段(小时)统计参与人数 */
    List<Map<String, Object>> analysisByTimeSlot();

    /** 活动质量评估(报名率vs签到率) */
    List<Map<String, Object>> analysisQuality();
}
