package com.hongchu.interceptor;

import com.hongchu.constant.JwtClaimsConstant;
import com.hongchu.context.BaseContext;
import com.hongchu.properties.JwtProperties;
import com.hongchu.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * jwt令牌校验的拦截器
 */
@Component
@Slf4j
public class JwtTokenAdminInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 校验jwt
     *
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        log.info("拦截器触发，请求路径：{}", request.getRequestURI());
//        // 先放行OPTIONS预检请求
//        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;

        //判断当前拦截到的是Controller的方法还是其他资源
        if (!(handler instanceof HandlerMethod)) {
            //当前拦截到的不是动态方法，直接放行
            log.info("非动态方法放行....");
            return true;
        }

        //1、从请求头中获取令牌
        String token = request.getHeader(jwtProperties.getAdminTokenName());

        //2、校验令牌
        try {
            log.info("Admin-jwt校验:{}", token);
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token);
            Long empId = Long.valueOf(claims.get(JwtClaimsConstant.PUB_ID).toString());
            int role = Integer.parseInt(claims.get(JwtClaimsConstant.ROLE).toString());
            log.info("当前用户id：{},是{}", empId, role == 0 ? "管理" : "老师/学生");
            BaseContext.setCurrentId(empId);
            //3、通过，放行
            return true;
        } catch (Exception ex) {
            //4、不通过，响应 401 状态码
            log.info("Admin-jwt校验未通过:{}",token);
            response.setStatus(401);
            return false;
        }
    }
}
