package com.mapper;

import com.pojo.User;
import com.pojo.Role;
import com.pojo.Permission;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 用户数据访问层接口
 */
@Mapper
public interface UserMapper {
    
    /**
     * 根据学号查找用户
     * @param studentId 学号
     * @return 用户对象，不存在则返回null
     */
    @Select("SELECT * FROM users WHERE student_id = #{studentId} AND status = 1")
    User findByStudentId(@Param("studentId") String studentId);
    
    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户对象，不存在则返回null
     */
    @Select("SELECT * FROM users WHERE username = #{username} AND status = 1")
    User findByUsername(@Param("username") String username);
    
    /**
     * 根据邮箱查找用户
     * @param email 邮箱
     * @return 用户对象，不存在则返回null
     */
    @Select("SELECT * FROM users WHERE email = #{email} AND status = 1")
    User findByEmail(@Param("email") String email);
    
    /**
     * 插入新用户
     * @param user 用户对象
     * @return 影响的行数
     */
    @Insert("INSERT INTO users (student_id, username, password, email, name, phone, " +
            "class_name, major, grade, status, created_at, updated_at) " +
            "VALUES (#{studentId}, #{username}, #{password}, #{email}, #{name}, #{phone}, " +
            "#{className}, #{major}, #{grade}, 1, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int insertUser(User user);
    
    /**
     * 检查学号是否已存在
     * @param studentId 学号
     * @return 存在返回true，不存在返回false
     */
    @Select("SELECT COUNT(*) > 0 FROM users WHERE student_id = #{studentId}")
    boolean existsByStudentId(@Param("studentId") String studentId);
    
    /**
     * 检查用户名是否已存在
     * @param username 用户名
     * @return 存在返回true，不存在返回false
     */
    @Select("SELECT COUNT(*) > 0 FROM users WHERE username = #{username}")
    boolean existsByUsername(@Param("username") String username);
    
    /**
     * 检查邮箱是否已存在
     * @param email 邮箱
     * @return 存在返回true，不存在返回false
     */
    @Select("SELECT COUNT(*) > 0 FROM users WHERE email = #{email}")
    boolean existsByEmail(@Param("email") String email);
    
    /**
     * 根据用户ID查询用户的所有角色
     * @param userId 用户ID
     * @return 角色列表
     */
    @Select("SELECT r.* FROM roles r " +
            "JOIN user_roles ur ON r.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId}")
    List<Role> findRolesByUserId(@Param("userId") Integer userId);
    
    /**
     * 根据用户ID查询用户的所有权限
     * @param userId 用户ID
     * @return 权限列表
     */
    @Select("SELECT DISTINCT p.* FROM permissions p " +
            "JOIN role_permissions rp ON p.permission_id = rp.permission_id " +
            "JOIN user_roles ur ON rp.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId}")
    List<Permission> findPermissionsByUserId(@Param("userId") Integer userId);
    
    /**
     * 为用户分配角色
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 影响的行数
     */
    @Insert("INSERT INTO user_roles (user_id, role_id) VALUES (#{userId}, #{roleId})")
    int insertUserRole(@Param("userId") Integer userId, @Param("roleId") Integer roleId);
}