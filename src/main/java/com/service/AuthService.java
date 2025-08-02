package com.service;

import com.config.Result;
import com.dto.LoginRequest;
import com.dto.RegisterRequest;

/**
 * 认证服务接口
 * 提供用户登录、注册等认证相关功能
 */
public interface AuthService {
    
    /**
     * 用户登录
     * @param loginRequest 登录请求对象
     * @return 登录结果，包含JWT令牌等信息
     */
    Result login(LoginRequest loginRequest);
    
    /**
     * 用户注册
     * @param registerRequest 注册请求对象
     * @return 注册结果
     */
    Result register(RegisterRequest registerRequest);
    
    /**
     * 用户登出
     * @param token JWT令牌
     * @return 登出结果
     */
    Result logout(String token);
    
    /**
     * 刷新令牌
     * @param token 当前JWT令牌
     * @return 新的JWT令牌
     */
    Result refreshToken(String token);
}