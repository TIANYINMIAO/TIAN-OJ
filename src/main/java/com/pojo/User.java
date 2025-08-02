package com.pojo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * 用户实体类
 * 对应数据库中的users表
 */
@Data
public class User {
    /**
     * 用户主键ID
     */
    private Integer userId;
    
    /**
     * 学号（唯一标识）
     */
    private String studentId;
    
    /**
     * 用户名（登录用）
     */
    private String username;
    
    /**
     * 密码（加密存储）
     */
    private String password;
    
    /**
     * 邮箱地址
     */
    private String email;
    
    /**
     * 真实姓名
     */
    private String name;
    
    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 班级名称
     */
    private String className;
    
    /**
     * 专业
     */
    private String major;
    
    /**
     * 年级
     */
    private String grade;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 账户状态：1-正常，0-禁用
     */
    private Integer status;
    
    /**
     * 总分数
     */
    private Integer totalScore;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 用户关联的角色集合
     */
    private Set<Role> roles;
}
