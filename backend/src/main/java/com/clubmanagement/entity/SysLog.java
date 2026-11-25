package com.clubmanagement.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 操作日志实体类
 */
@Data
public class SysLog implements Serializable {
    
    /** 日志ID */
    private Long id;
    
    /** 操作人用户名 */
    private String username;
    
    /** 操作人姓名 */
    private String operatorName;
    
    /** 操作类型（登录/新增/修改/删除/导出等） */
    private String operationType;
    
    /** 操作内容 */
    private String content;
    
    /** IP地址 */
    private String ipAddress;
    
    /** 操作时间 */
    private Date createTime;
}
