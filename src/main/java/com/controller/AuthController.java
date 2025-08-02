package com.controller;

import com.config.Result;
import com.dto.LoginRequest;
import com.dto.RegisterRequest;
import com.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 认证控制器
 * 提供统一的登录、注册、登出等认证接口
 */
@RestController
@RequestMapping("/auth")
@Slf4j
@Validated
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * 用户登录接口
     * 支持普通用户和管理员登录
     * @param loginRequest 登录请求对象
     * @return 登录结果，包含JWT令牌等信息
     */
    @PostMapping("/login")
    public Result login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("收到登录请求 - 标识: {}, 类型: {}", 
                loginRequest.getIdentifier(), loginRequest.getUserType());
        return authService.login(loginRequest);
    }
    
    /**
     * 用户注册接口
     * 仅支持普通用户注册
     * @param registerRequest 注册请求对象
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result register(@Valid @RequestBody RegisterRequest registerRequest) {
        log.info("收到注册请求 - 学号: {}, 姓名: {}", 
                registerRequest.getStudentId(), registerRequest.getName());
        return authService.register(registerRequest);
    }
    
    /**
     * 用户登出接口
     * @param request HTTP请求对象，用于获取Authorization头
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Result logout(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            log.info("收到登出请求");
            return authService.logout(token);
        }
        return Result.error("无效的令牌");
    }
    
    /**
     * 刷新令牌接口
     * @param request HTTP请求对象，用于获取Authorization头
     * @return 新的JWT令牌
     */
    @PostMapping("/refresh")
    public Result refreshToken(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            log.info("收到刷新令牌请求");
            return authService.refreshToken(token);
        }
        return Result.error("无效的令牌");
    }
}