package com.clubmanagement.mapper;

import com.clubmanagement.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户Mapper接口
 */
public interface SysUserMapper {

    /** 根据用户名查询用户 */
    SysUser findByUsername(@Param("username") String username);

    /** 根据ID查询用户 */
    SysUser findById(@Param("id") Long id);

    /** 分页查询用户列表 */
    List<SysUser> findList(@Param("username") String username,
                           @Param("name") String name,
                           @Param("roleId") Long roleId,
                           @Param("status") Integer status);

    /** 新增用户 */
    int insert(SysUser user);

    /** 更新用户信息 */
    int update(SysUser user);

    /** 逻辑删除用户 */
    int deleteById(@Param("id") Long id);

    /** 更新用户密码 */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /** 更新用户头像 */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);

    /** 查询所有社团负责人 */
    List<SysUser> findClubLeaders();

    /** 查询所有学生 */
    List<SysUser> findStudents(@Param("studentNo") String studentNo,
                               @Param("name") String name,
                               @Param("grade") String grade,
                               @Param("major") String major);

    /** 根据学号查询用户 */
    SysUser findByStudentNo(@Param("studentNo") String studentNo);

    /** 统计用户总数 */
    int countTotal();

    /** 统计学生总数 */
    int countStudents();
}
