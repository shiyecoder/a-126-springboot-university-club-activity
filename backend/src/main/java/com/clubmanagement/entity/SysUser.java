package com.clubmanagement.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 用户实体类
 */
@Data
public class SysUser implements Serializable {
    
    /** 用户ID */
    private Long id;
    
    /** 用户名 */
    private String username;
    
    /** 密码 */
    private String password;
    
    /** 姓名 */
    private String name;
    
    /** 学号 */
    private String studentNo;
    
    /** 性别（0女 1男） */
    private Integer gender;
    
    /** 年级 */
    private String grade;
    
    /** 专业 */
    private String major;
    
    /** 手机号 */
    private String phone;
    
    /** 邮箱 */
    private String email;
    
    /** 头像路径 */
    private String avatar;
    
    /** 状态（0禁用 1启用） */
    private Integer status;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 更新时间 */
    private Date updateTime;
    
    /** 是否删除（0否 1是） */
    private Integer deleted;
    
    /** 角色ID（非数据库字段） */
    private Long roleId;
    
    /** 角色名称（非数据库字段） */
    private String roleName;

    /** 角色编码（非数据库字段） */
    private String roleCode;
    
    /** 角色列表（非数据库字段） */
    private List<SysRole> roles;
}
