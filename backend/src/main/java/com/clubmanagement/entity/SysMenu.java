package com.clubmanagement.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 菜单实体类
 */
@Data
public class SysMenu implements Serializable {
    
    /** 菜单ID */
    private Long id;
    
    /** 父菜单ID（0表示顶级菜单） */
    private Long parentId;
    
    /** 菜单名称 */
    private String menuName;
    
    /** 路由路径 */
    private String path;
    
    /** 组件路径 */
    private String component;
    
    /** 菜单图标 */
    private String icon;
    
    /** 排序号 */
    private Integer sortOrder;
    
    /** 菜单类型（0目录 1菜单） */
    private Integer menuType;
    
    /** 是否隐藏（0显示 1隐藏） */
    private Integer hidden;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 子菜单列表（非数据库字段） */
    private List<SysMenu> children;
}
