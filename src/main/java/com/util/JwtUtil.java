package com.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

import static com.config.Codes.SECRET_KEY;

/**
 * JWT工具类
 * 用于生成、解析和验证JWT令牌
 */
@Component
@Slf4j
public class JwtUtil {

    /**
     * 令牌过期时间（毫秒）- 24小时
     */
    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000L;

    /**
     * 生成JWT令牌（包含角色和权限）
     * @param username 用户名
     * @param roles 用户角色列表
     * @param permissions 用户权限列表
     * @return JWT令牌字符串
     */
    public String generateToken(String username, List<String> roles, List<String> permissions) {
        try {
            return Jwts.builder()
                    .setSubject(username) // 设置用户名
                    .claim("roles", roles) // 添加角色信息到载荷中
                    .claim("permissions", permissions) // 添加权限信息到载荷中
                    .setIssuedAt(new Date()) // 签发时间
                    .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // 过期时间
                    .signWith(SignatureAlgorithm.HS512, SECRET_KEY) // 使用 HS512 签名算法和密钥
                    .compact();
        } catch (Exception e) {
            log.error("生成JWT令牌失败", e);
            throw new RuntimeException("生成JWT令牌失败", e);
        }
    }

    /**
     * 生成JWT令牌（重载方法，兼容旧版本）
     * @param username 用户名
     * @param roles 用户角色列表
     * @return JWT令牌字符串
     */
    public String generateToken(String username, List<String> roles) {
        return generateToken(username, roles, null);
    }

    /**
     * 从JWT令牌中提取所有声明
     * @param token JWT令牌
     * @return Claims对象，包含所有载荷信息
     */
    public Claims extractClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY)  // 设置签名密钥
                    .build()
                    .parseClaimsJws(token)  // 解析 JWT
                    .getBody();  // 获取 JWT 的 Body 部分
        } catch (Exception e) {
            log.error("解析JWT令牌失败: {}", token, e);
            throw new RuntimeException("解析JWT令牌失败", e);
        }
    }

    /**
     * 从JWT令牌中提取用户名
     * @param token JWT令牌
     * @return 用户名
     */
    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    /**
     * 从JWT令牌中提取角色列表
     * @param token JWT令牌
     * @return 角色列表
     */
    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        Claims claims = extractClaims(token);
        return claims.get("roles", List.class);
    }

    /**
     * 从JWT令牌中提取权限列表
     * @param token JWT令牌
     * @return 权限列表
     */
    @SuppressWarnings("unchecked")
    public List<String> extractPermissions(String token) {
        Claims claims = extractClaims(token);
        return claims.get("permissions", List.class);
    }

    /**
     * 从JWT令牌中提取过期时间
     * @param token JWT令牌
     * @return 过期时间
     */
    public Date extractExpiration(String token) {
        return extractClaims(token).getExpiration();
    }

    /**
     * 检查令牌是否过期
     * @param token JWT令牌
     * @return 过期返回true，未过期返回false
     */
    public boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date());
        } catch (Exception e) {
            log.error("检查令牌过期状态失败", e);
            return true; // 出现异常时认为令牌已过期
        }
    }

    /**
     * 验证令牌是否有效
     * @param token JWT令牌
     * @param username 用户名
     * @return 有效返回true，无效返回false
     */
    public boolean validateToken(String token, String username) {
        try {
            final String extractedUsername = extractUsername(token);
            return (extractedUsername.equals(username) && !isTokenExpired(token));
        } catch (Exception e) {
            log.error("验证令牌失败", e);
            return false;
        }
    }

    /**
     * 验证令牌是否有效（不验证用户名）
     * @param token JWT令牌
     * @return 有效返回true，无效返回false
     */
    public boolean validateToken(String token) {
        try {
            return !isTokenExpired(token);
        } catch (Exception e) {
            log.error("验证令牌失败", e);
            return false;
        }
    }
}
