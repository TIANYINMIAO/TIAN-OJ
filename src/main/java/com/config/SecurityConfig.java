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
        http.csrf().disable()
                .authorizeRequests()
                .antMatchers("/auth/**").permitAll()
                .antMatchers("/gcs/user/register", "/gcs/user/login").permitAll()
                .antMatchers("/index.html", "/").permitAll()
                .antMatchers("/dashboard.html").permitAll()
                // 添加这一行：允许访问管理员仪表板页面
                .antMatchers("/admin-dashboard.html").permitAll()
                .antMatchers("/static/**", "/css/**", "/js/**", "/images/**").permitAll()
                .antMatchers("/*.css", "/*.js", "/*.ico", "/*.png", "/*.jpg", "/*.gif").permitAll()
                .antMatchers("/gcs/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                .antMatchers("/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                .antMatchers("/teacher/**").hasAnyRole("TEACHER", "ADMIN", "SUPER_ADMIN")
                .antMatchers("/student/**").hasRole("STUDENT")
                .anyRequest().authenticated()
                .and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
    
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}