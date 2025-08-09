package com.hongchu.controller.login;

import com.hongchu.constant.JwtClaimsConstant;
import com.hongchu.dto.LoginDTO;
import com.hongchu.dto.PasswordChangeDTO;
import com.hongchu.entity.User;
import com.hongchu.properties.JwtProperties;
import com.hongchu.result.Result;
import com.hongchu.service.LoginService;
import com.hongchu.utils.JwtUtil;
import com.hongchu.vo.LoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/login")
@CrossOrigin
public class Login {
    @Autowired
    private JwtProperties jwtProperties;
    @Autowired private LoginService loginService;

    //  登录
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO){
        log.info("登录请求:{}",loginDTO);
        User user = loginService.login(loginDTO);

        //  创建jwt令牌token
        Map<String,Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.PUB_ID, user.getId());
        claims.put(JwtClaimsConstant.ROLE, user.getRole());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        // 封装数据
        LoginVO loginVO = LoginVO.builder()
                .id(user.getId())
                .userName(user.getUsername())
                .role(user.getRole())
                .token(token)
                .roleName(user.getRoleName())
                .build();

        return Result.success(loginVO);
    }

    //  修改密码
    @PutMapping("/editPassword")
    public Result<Object> changePassword(@RequestBody PasswordChangeDTO passChangeDTO){
        log.info("修改密码请求:{}",passChangeDTO);
        loginService.changePassword(passChangeDTO);
        return Result.success();
    }

    //  找回密码
    @PutMapping("/reFindPassword")
    public Result<Object> reFindPassword(@RequestBody PasswordChangeDTO passChangeDTO){
        log.info("修改密码请求:{}",passChangeDTO);
        loginService.changePassword(passChangeDTO);
        return Result.success();
    }

    //  注册账号
    @PostMapping("/reg")
    public Result<Object> register(@RequestBody  LoginDTO dto){
        log.info("账号注册:{}",dto);
        loginService.reg(dto);
        return Result.success();
    }
}
