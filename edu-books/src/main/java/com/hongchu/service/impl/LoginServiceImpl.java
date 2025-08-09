package com.hongchu.service.impl;

import com.hongchu.constant.MessageConstant;
import com.hongchu.context.BaseContext;
import com.hongchu.dto.LoginDTO;
import com.hongchu.dto.PasswordChangeDTO;
import com.hongchu.entity.User;
import com.hongchu.exception.AccountNotFoundException;
import com.hongchu.exception.PasswordEditFailedException;
import com.hongchu.mapper.UserMapper;
import com.hongchu.service.LoginService;
import com.hongchu.utils.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class LoginServiceImpl implements LoginService {
    @Autowired
    private UserMapper userMapper;

    /**
     * 用户登录判断并返回信息
     * @param loginDTO
     * @return
     */
    @Override
    public User login(LoginDTO loginDTO) {
        String inputUsername = loginDTO.getUsername();
        String inputPassword = loginDTO.getPassword();

        //  1.查找用户
        User user = userMapper.getByUsername(inputUsername);
        log.info("用户信息:{}", user);

        //  2.判断是否存在该用户
        if (user == null) throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);

        //  3.判断用户密码是否正确
        if (!PasswordUtil.verify(inputPassword, user.getPassword()))
            throw new PasswordEditFailedException(MessageConstant.PASSWORD_ERROR);

        //  4.验证完毕返回结果
        user.setRoleName();
        return user;
    }


    /**
     * 修改密码
     *
     * @param passChangeDTO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(PasswordChangeDTO passChangeDTO) {
        //  获取jwt令牌解析出用户id并交由ThreadLocal贯穿全文
        Long userId = BaseContext.getCurrentId();   //  封装了ThreadLocal
        //  到数据库中去查询出版社相关信息
        User user = userMapper.getByID(userId);

        //  用变量表示方便下面写代码
        String newPassword = passChangeDTO.getNewPassword();
        String oldPassword = passChangeDTO.getOldPassword();

        //  判断用户是否存在
        if (user == null) throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);

        //  校验用户密码是否正确
        if (!PasswordUtil.verify(oldPassword, user.getPassword()))
            throw new PasswordEditFailedException(MessageConstant.PASSWORD_ERROR);

        //  校验新密码是否合法
        if (newPassword == null || newPassword.equals(" ") || newPassword.equals(oldPassword))
            throw new PasswordEditFailedException(MessageConstant.NEW_PASSWORD_ERROR);

        //  单向加密存储新密码
        userMapper.updatePassword(PasswordUtil.encrypt(newPassword), userId);
    }

    //  用户信息
    @Override
    public User userInfo() {
        Long userId = BaseContext.getCurrentId();
        log.info("用户获取信息-id:{},", userId);
        User user = userMapper.getByID(userId);

        // 添加 null 检查
        if (user == null) throw new RuntimeException("用户不存在"); // 或者返回 null/其他处理方式
        user.setRoleName();
        log.info("用户信息:{}", user);
        return user;
    }

    //  账号注册
    @Override
    public void reg(LoginDTO dto) {
        //  密码单向加密
        dto.setPassword(PasswordUtil.encrypt(dto.getPassword()));

        //  向数据库添加新密码和账户
        userMapper.reg(dto);
    }
}
