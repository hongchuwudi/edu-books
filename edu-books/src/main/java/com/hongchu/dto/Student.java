package com.hongchu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    private Integer id;
    private String name;
    private String gender;
    private Integer deptId;
    private Integer majorId;
    private Integer jobId;
    private Integer typeId;
    private Integer employmentStatus;
    private Date createTime;
    private Date updateTime;
    private Integer createUser;
    private Integer updateUser;
}