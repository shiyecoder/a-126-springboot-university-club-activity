package com.clubmanagement.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 角色实体类
 */
@Data
public class SysRole implements Serializable {
    
    /** 角色ID */
    private Long id;
    
    /** 角色名称 */
    private String roleName;
    
    /** 角色编码 */
    private String roleCode;
    
    /** 角色描述 */
    private String description;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 更新时间 */
    private Date updateTime;
    
    /** 菜单ID列表（非数据库字段，用于角色分配菜单） */
    private List<Long> menuIds;
}
