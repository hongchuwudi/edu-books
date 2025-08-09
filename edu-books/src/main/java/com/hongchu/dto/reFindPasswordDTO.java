package com.hongchu.dto;

import lombok.Data;
import org.springframework.context.annotation.Primary;

import javax.validation.constraints.Size;

@Data
public class reFindPasswordDTO {
    @Size(min = 6, max = 20, message = "旧密码长度应在6-20字符之间")private String newPassword;
    private String username;
    private String phone;
    private String email;
}
