package com.hongchu.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hongchu.dto.IssueQueryDTO;
import com.hongchu.dto.UserAddDTO;
import com.hongchu.dto.UserQueryDTO;
import com.hongchu.entity.Issue;
import com.hongchu.entity.User;
import com.hongchu.exception.BaseException;
import com.hongchu.mapper.IssueMapper;
import com.hongchu.mapper.UserMapper;
import com.hongchu.result.PageResult;
import com.hongchu.service.IssueService;
import com.hongchu.service.UserService;
import com.hongchu.utils.PasswordUtil;
import com.hongchu.vo.IssueVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public List<User> getAll() {
        return userMapper.getAll();
    }

    @Override
    public PageResult<User> pageQuery(Integer page, Integer pageSize, UserQueryDTO userQueryDTO) {
        PageHelper.startPage(page, pageSize);
        List<User> users = userMapper.listByCondition(userQueryDTO);
        PageInfo<User> pageInfo = new PageInfo<>(users);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public User getById(Long id) {
        return userMapper.getByID(id);
    }

    @Override
    public void delete(Long id) {
        // 实际项目中可能需要先检查用户是否存在
        userMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void add(UserAddDTO userAddDTO) {
        // 检查用户名是否已存在
        User existingUser = userMapper.getByUsername(userAddDTO.getUsername());
        if (existingUser != null) {
            throw new BaseException("用户名已存在");
        }

        // 密码加密
        String encryptedPassword = PasswordUtil.encrypt(userAddDTO.getPassword());

        User user = new User();
        BeanUtils.copyProperties(userAddDTO, user);
        user.setPassword(encryptedPassword);
        user.setIdNumber(userAddDTO.getIdNumber()); // 因为属性名不一致

        userMapper.insert(user);
    }

    @Override
    @Transactional
    public void update(User user) {
        // 先查询用户是否存在
        User existingUser = userMapper.getByID(user.getId());
        if (existingUser == null) throw new BaseException("用户不存在");

        // 更新前数据校验
        validateUserData(user);
        // 执行更新
        userMapper.update(user);
    }

    private void validateUserData(User user) {
        // 验证邮箱格式
        if (user.getEmail() != null && !user.getEmail().matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"))
            throw new BaseException("邮箱格式不正确");

        // 验证身份证号格式
        if (user.getIdNumber() != null && !user.getIdNumber().matches("^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}(\\d|[Xx])$"))
            throw new BaseException("身份证号格式不正确");
    }
}