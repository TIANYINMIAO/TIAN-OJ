package com.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

import static com.config.Codes.SECRET_KEY;

/**
 * JWT工具类
 * 用于生成、解析和验证JWT令牌
 */
@Component
public class JwtUtil {

    /**
     * 令牌过期时间（毫秒）- 20小时
     */
    private static final long EXPIRATION_TIME = 72000000L;

    /**
     * 生成JWT令牌
     * @param username 用户名
     * @param roles 用户角色列表
     * @return JWT令牌字符串
     */
    public String generateToken(String username, List<String> roles) {
        return Jwts.builder()
                .setSubject(username) // 设置用户名
                .claim("roles", roles) // 添加角色信息到载荷中
                .setIssuedAt(new Date()) // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // 过期时间
                .signWith(SignatureAlgorithm.HS512, SECRET_KEY) // 使用 HS512 签名算法和密钥
                .compact();
    }

    /**
     * 生成JWT令牌（重载方法，适配原有代码）
     * @param user 用户对象（需要有getUserName()方法）
     * @param roles 用户角色列表
     * @return JWT令牌字符串
     */
    public String generateToken(Object user, List<String> roles) {
        String username;
        try {
            // 通过反射调用getUserName()方法
            username = (String) user.getClass().getMethod("getUserName").invoke(user);
        } catch (Exception e) {
            throw new RuntimeException("无法获取用户名", e);
        }
        return generateToken(username, roles);
    }

    /**
     * 从JWT令牌中提取所有声明
     * @param token JWT令牌
     * @return Claims对象，包含所有载荷信息
     */
    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)  // 设置签名密钥
                .build()
                .parseClaimsJws(token)  // 解析 JWT
                .getBody();  // 获取 JWT 的 Body 部分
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
     * 从JWT令牌中提取过期时间
     * @param token JWT令牌
     * @return 过期时间
     */
    public Date extractExpiration(String token) {
        return extractClaims(token).getExpiration();
    }

    /**
     * 检查JWT令牌是否过期
     * @param token JWT令牌
     * @return 如果过期返回true，否则返回false
     */
    public boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date());
        } catch (Exception e) {
            return true; // 如果解析失败，认为令牌无效
        }
    }

    /**
     * 验证JWT令牌是否有效
     * @param token JWT令牌
     * @param username 要验证的用户名
     * @return 如果令牌有效且用户名匹配返回true，否则返回false
     */
    public boolean validateToken(String token, String username) {
        try {
            String tokenUsername = extractUsername(token);
            return tokenUsername.equals(username) && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 验证JWT令牌是否有效（不验证用户名）
     * @param token JWT令牌
     * @return 如果令牌有效返回true，否则返回false
     */
    public boolean validateToken(String token) {
        try {
            extractClaims(token);
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 刷新JWT令牌
     * @param token 原JWT令牌
     * @return 新的JWT令牌
     */
    public String refreshToken(String token) {
        try {
            Claims claims = extractClaims(token);
            String username = claims.getSubject();
            @SuppressWarnings("unchecked")
            List<String> roles = claims.get("roles", List.class);
            return generateToken(username, roles);
        } catch (Exception e) {
            throw new RuntimeException("无法刷新令牌", e);
        }
    }
}
