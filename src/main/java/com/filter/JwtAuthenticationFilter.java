package com.filter;

import com.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT认证过滤器
 * 用于处理每个HTTP请求的JWT令牌验证
 */
@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /**
     * 注入JWT工具类
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 过滤器核心方法，处理每个HTTP请求
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param filterChain 过滤器链，用于继续执行后续过滤器
     * @throws ServletException Servlet异常
     * @throws IOException IO异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 获取请求路径
        String requestPath = request.getRequestURI();
        log.debug("处理请求: {}", requestPath);

        // 从请求头中获取Authorization字段
        String authorizationHeader = request.getHeader("Authorization");

        // 检查Authorization头是否存在且以"Bearer "开头
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            // 提取JWT令牌（去掉"Bearer "前缀）
            String token = authorizationHeader.substring(7);

            try {
                // 使用JwtUtil验证令牌
                if (jwtUtil.validateToken(token)) {
                    // 从载荷中提取用户名
                    String username = jwtUtil.extractUsername(token);
                    log.debug("从JWT中提取用户名: {}", username);

                    // 从载荷中提取角色列表
                    List<String> roles = jwtUtil.extractRoles(token);
                    if (roles == null) {
                        roles = new ArrayList<>();
                    }
                    log.debug("从JWT中提取角色: {}", roles);

                    // 从载荷中提取权限列表
                    List<String> permissions = jwtUtil.extractPermissions(token);
                    if (permissions == null) {
                        permissions = new ArrayList<>();
                    }
                    log.debug("从JWT中提取权限: {}", permissions);

                    // 将角色和权限转换为Spring Security的权限对象
                    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                    
                    // 添加角色权限（每个角色前面加上"ROLE_"前缀）
                    authorities.addAll(roles.stream()
                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                            .collect(Collectors.toList()));
                    
                    // 添加功能权限
                    authorities.addAll(permissions.stream()
                            .map(SimpleGrantedAuthority::new)
                            .collect(Collectors.toList()));

                    log.debug("用户权限列表: {}", authorities);

                    // 创建认证对象
                    UsernamePasswordAuthenticationToken authenticationToken =
                            new UsernamePasswordAuthenticationToken(username, null, authorities);

                    // 将认证对象设置到Spring Security上下文中
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                    
                    log.debug("用户 {} 认证成功", username);
                } else {
                    log.warn("JWT令牌验证失败");
                }
            } catch (Exception e) {
                log.error("JWT令牌处理异常: {}", e.getMessage());
                // 清除可能存在的认证信息
                SecurityContextHolder.clearContext();
            }
        } else {
            log.debug("请求中未包含有效的Authorization头");
        }

        // 继续执行过滤器链
        filterChain.doFilter(request, response);
    }
}
