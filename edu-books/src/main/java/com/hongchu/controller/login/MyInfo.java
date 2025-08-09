package com.hongchu.controller.login;

import com.hongchu.dto.PublisherQueryDTO;
import com.hongchu.entity.Publisher;
import com.hongchu.entity.User;
import com.hongchu.result.PageResult;
import com.hongchu.result.Result;
import com.hongchu.service.LoginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/login/my")
@CrossOrigin
public class MyInfo {
    @Autowired
    private LoginService loginService;

    @GetMapping("/info")
    public Result<User> queryPublishers() {
        log.info("用户获取信息....");
        User user = loginService.userInfo();
        return Result.success(user);
    }
}
