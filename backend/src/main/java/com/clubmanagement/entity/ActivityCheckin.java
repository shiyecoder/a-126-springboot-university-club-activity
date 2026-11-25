package com.clubmanagement.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 活动签到实体类
 */
@Data
public class ActivityCheckin implements Serializable {
    
    /** 签到ID */
    private Long id;
    
    /** 活动ID */
    private Long activityId;
    
    /** 活动名称（非数据库字段） */
    private String activityName;
    
    /** 用户ID */
    private Long userId;
    
    /** 用户姓名（非数据库字段） */
    private String userName;
    
    /** 学号（非数据库字段） */
    private String studentNo;
    
    /** 签到状态（0未签到 1已签到） */
    private Integer status;
    
    /** 签到时间 */
    private Date checkinTime;
    
    /** 签到开始时间（非数据库字段，查询用） */
    private Date startTime;
    
    /** 签到结束时间（非数据库字段，查询用） */
    private Date endTime;
    
    /** 创建时间 */
    private Date createTime;
}
