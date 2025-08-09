package com.hongchu.dto;

import lombok.Data;

import javax.validation.constraints.*;

@Data
public class UserAddDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度必须在4-20个字符之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    private String password;

    @NotNull(message = "角色不能为空")
    private Integer role;

    private Integer status = 1;  // 默认启用

    private String sex;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String picture;

    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}(\\d|[Xx])$", 
             message = "身份证号格式不正确")
    private String idNumber;

    private String school;

    @Email(message = "邮箱格式不正确")
    private String email;
}