package com.hongchu.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO implements Serializable {
    private Long id;            //  id
    private String userName;    //  用户名
    private String token;       //  JWT令牌
    private Integer role;       //  角色0-admin...

    private String roleName;    //  用户角色名称
}
