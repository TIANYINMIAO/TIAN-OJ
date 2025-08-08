package com.mapper;

import com.dto.UserDto;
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
            "VALUES (#{studentId}, #{username}, #{password}, #{email}, #{name}, #{phone}, #{className}, " +
            "#{major}, #{grade}, 1, NOW(), NOW())")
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

    /**
     * 查询所有用户
     * @return 用户列表
     */
    @Select("SELECT user_id AS userId, student_id AS studentId, name, password, class_name AS className, status FROM users")
    List<UserDto> findAll();

    /**
     * 根据ID修改用户
     * @param user 用户信息
     * @return 影响的行数
     */
    @Update("UPDATE users SET  " +
            "password = #{password}, name = #{name}, " +
            "class_name = #{className}, " +
            "status = #{status} " +
            "WHERE student_id = #{studentId}")
    int updateUser(User user);

    /**
     * 根据学号查询用户ID
     * @param studentId 学号
     * @return 用户ID
     */
    @Select("SELECT user_id FROM users WHERE student_id = #{studentId}")
    Integer findUserIdByStudentId(@Param("studentId") String studentId);

    /**
     * 删除用户信息
     * 需要有DELETE权限
     * @param
     * @return 删除结果
     */
    // 1. 删除用户角色关联
    @Delete("DELETE FROM user_roles WHERE user_id = #{userId}")
    int deleteUserRoles(@Param("userId") Integer userId);

    // 2. 删除用户评论
    @Delete("DELETE FROM comments WHERE user_id = #{userId}")
    int deleteUserComments(@Param("userId") Integer userId);

    // 3. 删除用户帖子（注意：这会级联删除帖子的所有评论）
    @Delete("DELETE FROM forum_posts WHERE user_id = #{userId}")
    int deleteUserPosts(@Param("userId") Integer userId);

    // 4. 删除用户提交记录
    @Delete("DELETE FROM submissions WHERE user_id = #{userId}")
    int deleteUserSubmissions(@Param("userId") Integer userId);

    // 5. 删除操作日志（）
    @Delete("DELETE FROM operation_logs WHERE user_id = #{userId}")
    int deleteUserOperationLogs(@Param("userId") Integer userId);

    // 6. 删除登录日志
    @Delete("DELETE FROM login_logs WHERE user_id = #{userId}")
    int deleteUserLoginLogs(@Param("userId") Integer userId);

    // 7. 最后删除用户记录
    @Delete("DELETE FROM users WHERE user_id = #{userId}")
    int hardDeleteUserById(@Param("userId") Integer userId);

    @Update("UPDATE comments SET parent_comment_id = NULL WHERE parent_comment_id IN (SELECT comment_id FROM (SELECT comment_id FROM comments WHERE user_id = #{userId}) AS temp)")
    int updateOrphanComments(@Param("userId") Integer userId);
}