package com.dto;

import lombok.Data;

@Data
public class AdminDto {

    private int adminId;
    private String username;
    private String name;
    private Integer status;
    private String department;
}
