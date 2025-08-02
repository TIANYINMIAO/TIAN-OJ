package com.filter;

import com.util.JwtUtil;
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
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT认证过滤器
 * 用于处理每个HTTP请求的JWT令牌验证
 */
@Component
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

        // 添加调试日志
        System.out.println("doFilterInternal 被调用");

        // 从请求头中获取Authorization字段
        String authorizationHeader = request.getHeader("Authorization");

        // 添加调试日志
        System.out.println("Authorization Header: " + authorizationHeader);

        // 检查Authorization头是否存在且以"Bearer "开头
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            // 提取JWT令牌（去掉"Bearer "前缀）
            String token = authorizationHeader.substring(7);

            try {
                // 使用JwtUtil验证令牌
                if (jwtUtil.validateToken(token)) {
                    // 从载荷中提取用户名
                    String username = jwtUtil.extractUsername(token);

                    // 添加调试日志
                    System.out.printf("用户名: %s\n", username);

                    // 从载荷中提取角色列表
                    List<String> roles = jwtUtil.extractRoles(token);

                    // 添加调试日志
                    System.out.println("用户角色: " + roles);

                    // 将角色字符串转换为Spring Security的权限对象
                    // 每个角色前面加上"ROLE_"前缀，这是Spring Security的约定
                    List<SimpleGrantedAuthority> authorities = null;
                    if (roles != null && !roles.isEmpty()) {
                        authorities = roles.stream()
                                .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                                .collect(Collectors.toList());
                    }

                    // 创建认证令牌对象
                    // 参数：用户名、凭据（设为null因为已通过JWT验证）、权限列表
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(username, null, authorities);

                    // 将认证信息设置到Spring Security上下文中
                    // 后续的请求处理可以通过SecurityContextHolder获取当前用户信息
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    // 也可以将用户信息存入请求属性中，以便控制器中直接访问
                    request.setAttribute("username", username);
                    request.setAttribute("roles", roles);

                    // 添加调试日志
                    System.out.println("请求路径: " + request.getRequestURI());
                    System.out.println("当前用户认证信息: " + SecurityContextHolder.getContext().getAuthentication());
                    System.out.println("用户权限: " + authorities);
                } else {
                    // 令牌验证失败
                    System.out.println("JWT令牌验证失败");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"error\":\"Invalid or expired token\"}");
                    return;
                }

            } catch (Exception e) {
                // JWT解析失败，返回401未授权状态
                System.out.println("JWT解析异常: " + e.getMessage());
                e.printStackTrace();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\":\"Token parsing failed\"}");
                return;
            }
        }

        // 继续执行过滤器链中的下一个过滤器
        filterChain.doFilter(request, response);
    }
}
