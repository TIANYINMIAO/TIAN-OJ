package com.config;

import com.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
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
     * 密码加密器Bean
     * @return BCrypt密码加密器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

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
                .antMatchers("/gcs/user/register", "/gcs/user/login").permitAll() // 兼容旧版接口
                .antMatchers("/index.html", "/").permitAll() // 允许访问登录页面
                .antMatchers("/dashboard.html").permitAll() // 允许访问仪表板页面
                .antMatchers("/static/**", "/css/**", "/js/**", "/images/**").permitAll() // 静态资源目录
                .antMatchers("/*.css", "/*.js", "/*.ico", "/*.png", "/*.jpg", "/*.gif").permitAll() // 根目录静态文件
                .antMatchers("/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN") // 管理员接口需要管理员角色
                .antMatchers("/teacher/**").hasAnyRole("TEACHER", "ADMIN", "SUPER_ADMIN") // 教师接口
                .antMatchers("/student/**").hasRole("STUDENT") // 学生接口需要学生角色
                .anyRequest().authenticated()               // 其他所有请求都需要认证
                .and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS); // 无状态会话管理
    
        // 在用户名密码认证过滤器之前添加JWT过滤器
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}