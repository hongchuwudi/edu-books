package com.hongchu.service;

import com.hongchu.dto.LoginDTO;
import com.hongchu.dto.PasswordChangeDTO;
import com.hongchu.entity.User;

public interface LoginService {
    User login(LoginDTO loginDTO);

    void changePassword(PasswordChangeDTO passChangeDTO);

    User userInfo();

    //  账号注册
    void reg(LoginDTO dto);
}
