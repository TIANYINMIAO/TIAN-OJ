package com.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 登录请求数据传输对象
 */
@Data
public class LoginRequest {
    /**
     * 登录标识（可以是用户名、学号或邮箱）
     */
    @NotBlank(message = "登录标识不能为空")
    private String identifier;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    
    /**
     * 用户类型：USER-普通用户，ADMIN-管理员
     */
    @NotBlank(message = "用户类型不能为空")
    private String userType;
}