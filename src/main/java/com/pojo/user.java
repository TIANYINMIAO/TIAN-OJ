package com.pojo;

import lombok.Data;

import java.util.Set;

@Data
public class user {
    /**
     * 学生信息
     */
    private Integer userId;
    private String StudentId;
    private String password;
    private String email;
    private String userName;
    private String avatar;
    private String className;
    private Integer status;
    private String role;
    private Set<Role> roles;  // 关联角色
}
