package com.clubmanagement.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 社团实体类
 */
@Data
public class Club implements Serializable {
    
    /** 社团ID */
    private Long id;
    
    /** 社团名称 */
    private String clubName;
    
    /** 社团类型（学术类/文体类/公益类/科技类/其他） */
    private String clubType;
    
    /** 负责人ID */
    private Long leaderId;
    
    /** 负责人姓名（非数据库字段） */
    private String leaderName;
    
    /** 指导老师 */
    private String advisor;
    
    /** 社团简介 */
    private String description;
    
    /** 社团Logo路径 */
    private String logo;
    
    /** 成员数量 */
    private Integer memberCount;
    
    /** 成立时间 */
    private Date foundDate;
    
    /** 状态（0停用 1正常） */
    private Integer status;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 更新时间 */
    private Date updateTime;
    
    /** 是否删除（0否 1是） */
    private Integer deleted;
}
