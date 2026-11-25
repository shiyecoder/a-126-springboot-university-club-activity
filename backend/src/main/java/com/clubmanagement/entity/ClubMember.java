package com.clubmanagement.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 社团成员实体类
 */
@Data
public class ClubMember implements Serializable {
    
    /** 记录ID */
    private Long id;
    
    /** 社团ID */
    private Long clubId;
    
    /** 社团名称（非数据库字段） */
    private String clubName;
    
    /** 用户ID */
    private Long userId;
    
    /** 用户姓名（非数据库字段） */
    private String userName;
    
    /** 学号（非数据库字段） */
    private String studentNo;
    
    /** 年级（非数据库字段） */
    private String grade;
    
    /** 专业（非数据库字段） */
    private String major;
    
    /** 成员角色（社长/副社长/部长/普通成员） */
    private String memberRole;
    
    /** 加入时间 */
    private Date joinTime;
    
    /** 创建时间 */
    private Date createTime;
}
