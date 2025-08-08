package com.dto;

import lombok.Data;

@Data
public class UserDto {
    /**
     * 用户主键ID
     */
    private Integer userId;

    /**
     * 学号（唯一标识）
     */
    private String studentId;

    /**
     * 真实姓名
     */
    private String name;

    /**
     * 密码（加密存储）
     */
    private String password;
    /**
     * 班级名称
     */
    private String className;

    /**
     * 账户状态：1-正常，0-禁用
     */
    private Integer status;

    /**
     * 用户角色
     */
    private String roleId;
}
