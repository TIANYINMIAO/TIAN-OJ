package com.service.impl;

import com.config.Codes;
import com.config.Result;
import com.dto.LoginRequest;
import com.dto.RegisterRequest;
import com.mapper.AdminMapper;
import com.mapper.RoleMapper;
import com.mapper.UserMapper;
import com.pojo.Admin;
import com.pojo.Permission;
import com.pojo.Role;
import com.pojo.User;
import com.service.AuthService;
import com.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 认证服务实现类
 * 实现用户登录、注册等认证相关功能
 */
@Service
@Slf4j
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private AdminMapper adminMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 密码加密器
     */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 用户登录实现
     * 支持用户名、学号、邮箱登录
     * @param loginRequest 登录请求对象
     * @return 登录结果
     */
    @Override
    public Result login(LoginRequest loginRequest) {
        try {
            String identifier = loginRequest.getIdentifier();
            String password = loginRequest.getPassword();
            String userType = loginRequest.getUserType();
            
            log.info("用户登录尝试 - 标识: {}, 类型: {}", identifier, userType);
            
            if ("USER".equals(userType)) {
                return handleUserLogin(identifier, password);
            } else if ("ADMIN".equals(userType)) {
                return handleAdminLogin(identifier, password);
            } else {
                log.warn("无效的用户类型: {}", userType);
                return Result.error("无效的用户类型");
            }
            
        } catch (Exception e) {
            log.error("登录过程中发生异常", e);
            return Result.error("登录失败，请稍后重试");
        }
    }
    
    /**
     * 处理普通用户登录
     * @param identifier 登录标识（用户名、学号或邮箱）
     * @param password 密码
     * @return 登录结果
     */
    private Result handleUserLogin(String identifier, String password) {
        User user = findUserByIdentifier(identifier);
        
        if (user == null) {
            log.info("用户不存在: {}", identifier);
            return Result.error(Codes.ERROR_2);
        }
        
        // 验证密码
//        if (!passwordEncoder.matches(password, user.getPassword())) {
//            log.info("用户密码错误: {}", identifier);
//            return Result.error(Codes.ERROR_5);
//        }

        // 验证密码
        if (!password.equals(user.getPassword())) {
            log.info("用户密码错误: {}", identifier);
            return Result.error(Codes.ERROR_5);
        }
        
        // 检查账户状态
        if (user.getStatus() == 0) {
            log.info("用户账户被禁用: {}", identifier);
            return Result.error(Codes.ERROR_3);
        }
        
        // 获取用户角色和权限
        List<Role> roles = userMapper.findRolesByUserId(user.getUserId());
        List<Permission> permissions = userMapper.findPermissionsByUserId(user.getUserId());
        
        // 生成JWT令牌
        List<String> roleNames = roles.stream()
                .map(Role::getRoleCode)
                .collect(Collectors.toList());
        
        List<String> permissionCodes = permissions.stream()
                .map(Permission::getPermissionCode)
                .collect(Collectors.toList());
        
        String token = jwtUtil.generateToken(user.getUsername(), roleNames, permissionCodes);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userType", "USER");
        result.put("userId", user.getUserId());
        result.put("username", user.getUsername());
        result.put("name", user.getName());
        result.put("studentId", user.getStudentId());
        result.put("roles", roleNames);
        result.put("permissions", permissionCodes);
        
        log.info("用户登录成功: {}", identifier);
        return Result.success(result);
    }
    
    /**
     * 处理管理员登录
     * @param identifier 登录标识（用户名、管理员编号或邮箱）
     * @param password 密码
     * @return 登录结果
     */
    private Result handleAdminLogin(String identifier, String password) {
        Admin admin = findAdminByIdentifier(identifier);
        
        if (admin == null) {
            log.info("管理员不存在: {}", identifier);
            return Result.error(Codes.ERROR_2);
        }
        
        // 验证密码
//        if (!passwordEncoder.matches(password, admin.getPassword())) {
//            log.info("管理员密码错误: {}", identifier);
//            return Result.error(Codes.ERROR_5);
//        }
        // 验证密码
        if (!password.equals(admin.getPassword())) {
            log.info("管理员密码错误: {}", identifier);
            return Result.error(Codes.ERROR_5);
        }
        
        // 检查账户状态
        if (admin.getStatus() == 0) {
            log.info("管理员账户被禁用: {}", identifier);
            return Result.error(Codes.ERROR_3);
        }
        
        // 获取管理员角色和权限
        List<Role> roles = adminMapper.findRolesByAdminId(admin.getAdminId());
        List<Permission> permissions = adminMapper.findPermissionsByAdminId(admin.getAdminId());
        
        // 生成JWT令牌
        List<String> roleNames = roles.stream()
                .map(Role::getRoleCode)
                .collect(Collectors.toList());
        
        List<String> permissionCodes = permissions.stream()
                .map(Permission::getPermissionCode)
                .collect(Collectors.toList());
        
        String token = jwtUtil.generateToken(admin.getUsername(), roleNames, permissionCodes);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userType", "ADMIN");
        result.put("adminId", admin.getAdminId());
        result.put("username", admin.getUsername());
        result.put("name", admin.getName());
        result.put("adminCode", admin.getAdminCode());
        result.put("roles", roleNames);
        result.put("permissions", permissionCodes);
        
        log.info("管理员登录成功: {}", identifier);
        return Result.success(result);
    }
    
    /**
     * 根据标识符查找用户
     * 支持用户名、学号、邮箱查找
     * @param identifier 标识符
     * @return 用户对象
     */
    private User findUserByIdentifier(String identifier) {
        // 先尝试用户名查找
        User user = userMapper.findByUsername(identifier);
        if (user != null) return user;
        
        // 再尝试学号查找
        user = userMapper.findByStudentId(identifier);
        if (user != null) return user;
        
        // 最后尝试邮箱查找
        return userMapper.findByEmail(identifier);
    }
    
    /**
     * 根据标识符查找管理员
     * 支持用户名、管理员编号、邮箱查找
     * @param identifier 标识符
     * @return 管理员对象
     */
    private Admin findAdminByIdentifier(String identifier) {
        // 先尝试用户名查找
        Admin admin = adminMapper.findByUsername(identifier);
        if (admin != null) return admin;
        
        // 再尝试管理员编号查找
        admin = adminMapper.findByAdminCode(identifier);
        if (admin != null) return admin;
        
        // 最后尝试邮箱查找
        return adminMapper.findByEmail(identifier);
    }
    
    /**
     * 用户注册实现
     * @param registerRequest 注册请求对象
     * @return 注册结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result register(RegisterRequest registerRequest) {
        try {
            log.info("用户注册尝试 - 学号: {}, 姓名: {}", 
                    registerRequest.getStudentId(), registerRequest.getName());
            
            // 检查学号是否已存在
            if (userMapper.existsByStudentId(registerRequest.getStudentId())) {
                log.info("学号已存在: {}", registerRequest.getStudentId());
                return Result.error("学号已存在");
            }
            
            // 创建用户对象
            User user = new User();
            user.setStudentId(registerRequest.getStudentId());
            user.setUsername(registerRequest.getName()); // 使用姓名作为用户名
            user.setName(registerRequest.getName());
            user.setClassName(registerRequest.getClassName());
            
            // 加密密码
            user.setPassword(registerRequest.getPassword());
            
            // 插入用户
            int result = userMapper.insertUser(user);
            if (result <= 0) {
                log.error("用户插入失败: {}", registerRequest.getName());
                return Result.error(Codes.ERROR_1);
            }
            
            // 为新用户分配默认角色（学生）
            Role studentRole = roleMapper.findByRoleCode("STUDENT");
            if (studentRole == null) {
                log.error("默认角色STUDENT不存在");
                throw new RuntimeException("系统错误：默认角色不存在");
            }
            
            userMapper.insertUserRole(user.getUserId(), studentRole.getRoleId());
            
            log.info("用户注册成功: {}", registerRequest.getName());
            return Result.success(Codes.SUCCESS);
            
        } catch (Exception e) {
            log.error("注册过程中发生异常", e);
            return Result.error("注册失败，请稍后重试");
        }
    }
    
    /**
     * 用户登出实现
     * @param token JWT令牌
     * @return 登出结果
     */
    @Override
    public Result logout(String token) {
        try {
            // 这里可以将token加入黑名单，防止被重复使用
            // 由于JWT是无状态的，简单实现可以直接返回成功
            log.info("用户登出成功");
            return Result.success("登出成功");
        } catch (Exception e) {
            log.error("登出过程中发生异常", e);
            return Result.error("登出失败");
        }
    }
    
    /**
     * 刷新令牌实现
     * @param token 当前JWT令牌
     * @return 新的JWT令牌
     */
    @Override
    public Result refreshToken(String token) {
        try {
            // 验证当前token是否有效
            if (!jwtUtil.validateToken(token)) {
                return Result.error("令牌无效");
            }
            
            // 提取用户信息
            String username = jwtUtil.extractUsername(token);
            List<String> roles = jwtUtil.extractRoles(token);
            List<String> permissions = jwtUtil.extractPermissions(token);
            
            // 生成新的token
            String newToken = jwtUtil.generateToken(username, roles, permissions);
            
            Map<String, Object> result = new HashMap<>();
            result.put("token", newToken);
            
            log.info("令牌刷新成功: {}", username);
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("刷新令牌过程中发生异常", e);
            return Result.error("刷新令牌失败");
        }
    }
}