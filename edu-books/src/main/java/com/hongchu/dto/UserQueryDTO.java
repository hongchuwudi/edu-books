package com.hongchu.dto;

import lombok.Data;

@Data
public class UserQueryDTO {
    private String username;   // 用户名模糊查询
    private String name;       // 姓名模糊查询
    private Integer role;      // 角色精确查询
    private Integer status;    // 状态精确查询
    private String school;     // 学校模糊查询
}