package com.hongchu.entity;


import com.github.pagehelper.PageInfo;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import lombok.*;

import java.util.Date;
import jakarta.persistence.Transient;
import org.apache.poi.ss.usermodel.Picture;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {
    @Id
    private Long id;                // 主键id
    private String username;        // 用户名 唯一
    private String password;        // 用户密码，sha-256单向加密存储 64位16进制码
    private Integer role;           // 用户角色 0-admin,1-teacher教师, 2-student学生,...
    private Integer status;         // 用户账号状态 0:禁用，1:启用
    private String sex;            // 性别 男或女
    private String name;           // 用户姓名
    private String idNumber;       // 身份证号 18位字符串
    private String school;         // 所在学校
    private String email;          // 电子邮箱
    private Date createTime;       // 创建时间
    private Date updateTime;       // 修改时间
    private String picture;        //  头像地址

    @Transient
    private String roleName; // 用户角色

    public void setRoleName() {
        if(role == 0)       roleName = "管理";
        else if(role == 1)  roleName = "教师";
        else if(role == 2)  roleName = "学生";
        //.......
    }

}
