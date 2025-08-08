package com.dto;

import lombok.Data;

/**
 * 管理员转用户请求DTO
 */
@Data
public class ConvertAdminToUserRequest {
    /**
     * 管理员ID
     */
    private Integer adminId;
    
    /**
     * 管理员编号（对应用户的学号）
     */
    private String adminCode;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 状态
     */
    private Integer status;
    /**
     * 部门
     */
    private String department;
}