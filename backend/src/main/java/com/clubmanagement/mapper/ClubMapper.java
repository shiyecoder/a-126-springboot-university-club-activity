package com.clubmanagement.mapper;

import com.clubmanagement.entity.Club;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 社团Mapper接口
 */
public interface ClubMapper {

    /** 分页查询社团列表 */
    List<Club> findList(@Param("clubName") String clubName,
                        @Param("clubType") String clubType,
                        @Param("status") Integer status);

    /** 根据ID查询社团 */
    Club findById(@Param("id") Long id);

    /** 新增社团 */
    int insert(Club club);

    /** 更新社团 */
    int update(Club club);

    /** 逻辑删除社团 */
    int deleteById(@Param("id") Long id);

    /** 根据负责人ID查询社团 */
    List<Club> findByLeaderId(@Param("leaderId") Long leaderId);

    /** 查询所有社团（下拉选择用） */
    List<Club> findAllActive();

    /** 统计社团总数 */
    int countTotal();

    /** 更新社团成员数量 */
    int updateMemberCount(@Param("id") Long id, @Param("count") Integer count);

    /** 各社团活动数量统计 */
    List<Map<String, Object>> countActivityByClub();

    /** 各社团成员数量统计 */
    List<Map<String, Object>> countMemberByClub();
}
