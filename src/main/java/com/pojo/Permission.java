package com.pojo;

import lombok.Data;

/**
 * 权限实体类
 * 对应数据库中的permissions表
 */
@Data
public class Permission {
    /**
     * 权限主键ID
     */
    private Integer permissionId;
    
    /**
     * 权限代码（唯一标识）
     */
    private String permissionCode;
    
    /**
     * 权限名称
     */
    private String permissionName;
    
    /**
     * 资源类型
     */
    private String resource;
    
    /**
     * 操作类型
     */
    private String action;
    
    /**
     * 权限描述
     */
    private String description;
}