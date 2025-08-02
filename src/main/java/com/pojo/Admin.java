package com.pojo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * 管理员实体类
 * 对应数据库中的admins表
 */
@Data
public class Admin {
    /**
     * 管理员主键ID
     */
    private Integer adminId;
    
    /**
     * 管理员编号（唯一标识）
     */
    private String adminCode;
    
    /**
     * 用户名（登录用）
     */
    private String username;
    
    /**
     * 密码（加密存储）
     */
    private String password;
    
    /**
     * 真实姓名
     */
    private String name;
    
    /**
     * 邮箱地址
     */
    private String email;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 部门
     */
    private String department;
    
    /**
     * 职位
     */
    private String position;
    
    /**
     * 账户状态：1-正常，0-禁用
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 管理员关联的角色集合
     */
    private Set<Role> roles;
}