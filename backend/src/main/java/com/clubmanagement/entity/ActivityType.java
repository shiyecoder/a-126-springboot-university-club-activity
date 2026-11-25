package com.clubmanagement.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 活动类型实体类
 */
@Data
public class ActivityType implements Serializable {
    
    /** 类型ID */
    private Long id;
    
    /** 类型名称 */
    private String typeName;
    
    /** 类型描述 */
    private String description;
    
    /** 创建时间 */
    private Date createTime;
}
