package com.clubmanagement.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 活动实体类
 */
@Data
public class Activity implements Serializable {
    
    /** 活动ID */
    private Long id;
    
    /** 活动名称 */
    private String activityName;
    
    /** 活动主题 */
    private String theme;
    
    /** 活动类型ID */
    private Long typeId;
    
    /** 活动类型名称（非数据库字段） */
    private String typeName;
    
    /** 所属社团ID */
    private Long clubId;
    
    /** 社团名称（非数据库字段） */
    private String clubName;
    
    /** 申请人ID */
    private Long applicantId;
    
    /** 申请人姓名（非数据库字段） */
    private String applicantName;
    
    /** 开始时间 */
    private Date startTime;
    
    /** 结束时间 */
    private Date endTime;
    
    /** 活动地点 */
    private String location;
    
    /** 参与人数上限 */
    private Integer maxParticipants;
    
    /** 已报名人数（非数据库字段） */
    private Integer registrationCount;
    
    /** 活动描述 */
    private String description;
    
    /** 活动封面图 */
    private String coverImage;
    
    /** 附件材料路径 */
    private String attachment;
    
    /** 活动状态（0草稿 1待审批 2已通过 3已驳回 4进行中 5已完成 6已取消） */
    private Integer status;
    
    /** 审批意见 */
    private String approvalComment;
    
    /** 审批人ID */
    private Long approverId;
    
    /** 审批时间 */
    private Date approvalTime;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 更新时间 */
    private Date updateTime;
    
    /** 是否删除（0否 1是） */
    private Integer deleted;
}
