package com.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import com.filter.JwtAuthenticationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security安全配置类
 * 配置HTTP安全策略、访问权限和JWT过滤器
 */
@Configuration
@EnableWebSecurity  // 启用Web安全功能
@EnableGlobalMethodSecurity(prePostEnabled = true)  // 启用方法级安全注解，如@PreAuthorize
public class SecurityConfig {

    /**
     * 注入自定义的JWT过滤器
     */
    @Autowired
    private JwtAuthenticationFilter jwtFilter;

    /**
     * 配置安全过滤链
     * @param http HttpSecurity对象，用于配置HTTP安全设置
     * @return SecurityFilterChain安全过滤链
     * @throws Exception 配置异常
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()                          // 禁用CSRF保护（因为使用JWT，无状态）
                .authorizeRequests()                        // 开始配置请求授权
                .antMatchers("/auth/**").permitAll()        // 认证相关接口允许所有人访问
                .antMatchers("/gcs/user/register", "/gcs/user/login").permitAll() // 用户注册接口允许所有人访问
                .antMatchers("/quiz/**").hasRole("USER")    // 测验相关接口需要USER角色
                .anyRequest().authenticated()               // 其他所有请求都需要认证
                .and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS); // 无状态会话管理

        // 在用户名密码认证过滤器之前添加JWT过滤器
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}