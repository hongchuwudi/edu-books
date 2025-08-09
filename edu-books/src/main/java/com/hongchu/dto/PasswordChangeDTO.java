package com.hongchu.dto;

import lombok.Data;

import javax.validation.constraints.Size;

@Data
public class PasswordChangeDTO {
    @Size(min = 6, max = 20, message = "旧密码长度应在6-20字符之间") String newPassword;
    @Size(min = 6, max = 20, message = "新密码长度应在6-20字符之间") String oldPassword;
}
