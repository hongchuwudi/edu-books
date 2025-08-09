package com.hongchu.service;

import com.hongchu.dto.UserAddDTO;
import com.hongchu.dto.UserQueryDTO;
import com.hongchu.entity.User;
import com.hongchu.result.PageResult;

import java.util.List;

public interface UserService {

    List<User> getAll();

    PageResult<User> pageQuery(Integer page, Integer pageSize, UserQueryDTO userQueryDTO);

    User getById(Long id);

    void delete(Long id);

    void add(UserAddDTO userAddDTO);

    void update(User user);
}
