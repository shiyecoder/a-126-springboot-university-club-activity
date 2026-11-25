package com.clubmanagement.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 公告实体类
 */
@Data
public class Announcement implements Serializable {
    
    /** 公告ID */
    private Long id;
    
    /** 公告标题 */
    private String title;
    
    /** 公告内容 */
    private String content;
    
    /** 封面图片 */
    private String coverImage;
    
    /** 发布人ID */
    private Long publisherId;
    
    /** 发布人姓名（非数据库字段） */
    private String publisherName;
    
    /** 状态（0下架 1上架） */
    private Integer status;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 更新时间 */
    private Date updateTime;
    
    /** 是否删除（0否 1是） */
    private Integer deleted;
}
