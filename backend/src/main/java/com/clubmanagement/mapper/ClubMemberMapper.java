package com.clubmanagement.mapper;

import com.clubmanagement.entity.ClubMember;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 社团成员Mapper接口
 */
public interface ClubMemberMapper {

    /** 分页查询社团成员列表 */
    List<ClubMember> findList(@Param("clubId") Long clubId,
                              @Param("userName") String userName,
                              @Param("studentNo") String studentNo,
                              @Param("memberRole") String memberRole);

    /** 添加成员 */
    int insert(ClubMember member);

    /** 移除成员 */
    int deleteById(@Param("id") Long id);

    /** 修改成员角色 */
    int updateRole(@Param("id") Long id, @Param("memberRole") String memberRole);

    /** 查询社团成员数量 */
    int countByClubId(@Param("clubId") Long clubId);

    /** 查询用户加入的社团 */
    List<ClubMember> findByUserId(@Param("userId") Long userId);
}
