package com.clubmanagement.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 活动报名实体类
 */
@Data
public class ActivityRegistration implements Serializable {
    
    /** 报名ID */
    private Long id;
    
    /** 活动ID */
    private Long activityId;
    
    /** 活动名称（非数据库字段） */
    private String activityName;

    /** 社团名称（非数据库字段） */
    private String clubName;

    /** 活动地点（非数据库字段） */
    private String location;

    /** 活动开始时间（非数据库字段） */
    private Date startTime;

    /** 活动结束时间（非数据库字段） */
    private Date endTime;
    
    /** 用户ID */
    private Long userId;
    
    /** 用户姓名（非数据库字段） */
    private String userName;
    
    /** 学号（非数据库字段） */
    private String studentNo;
    
    /** 报名状态（0待审核 1已通过 2已拒绝 3已取消） */
    private Integer status;
    
    /** 报名时间 */
    private Date createTime;
    
    /** 更新时间 */
    private Date updateTime;
}
