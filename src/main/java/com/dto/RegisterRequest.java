package com.dto;

import lombok.Data;
import javax.validation.constraints.*;

/**
 * 注册请求数据传输对象
 */
@Data
public class RegisterRequest {
    /**
     * 学号
     */
    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "^[0-9]{7,10}$", message = "学号格式不正确")
    private String studentId;
    
    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空")
    @Size(min = 2, max = 10, message = "姓名长度必须在2-10个字符之间")
    private String name;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    private String password;
    
    /**
     * 班级
     */
    private String className;
}