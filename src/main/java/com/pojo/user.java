package com.pojo;

import lombok.Data;

@Data
public class user {
    /**
     * 学生信息
     */
    private String StudentId;
    private String password;
    private String email;
    private String userName;
    private String avatar;
    private String className;
    private Integer status;
}
