//package com.mapper;
//
//import com.pojo.Role;
//import com.pojo.user;
//import org.apache.ibatis.annotations.*;
//
//import java.util.List;
//
//@Mapper
//public interface registerMapper {
//    @Insert("insert into users(student_id,password,user_name,class_name) values(#{studentId},#{password},#{userName},#{className})"
//            + " ON DUPLICATE KEY UPDATE password = #{password}")
//    int register(user user);
//
//    /**
//     * 插入新用户记录
//     * @param user 用户对象
//     * @return 影响的行数
//     *
//     * @Options注解配置：
//     * - useGeneratedKeys = true：使用数据库生成的主键
//     * - keyProperty = "userId"：将生成的主键值设置到user对象的userId属性
//     */
//    @Insert("INSERT INTO Users (student_id, username, password, email, name, avatar) " +
//            "VALUES (#{studentId}, #{username}, #{password}, #{email}, #{name}, #{avatar})")
//    @Options(useGeneratedKeys = true, keyProperty = "userId")
//    user insertUser(user user);
//
//    /**
//     * 根据角色代码查询角色信息
//     * @param roleCode 角色代码（如：USER、ADMIN）
//     * @return 角色对象，如果不存在则返回null
//     */
//    @Select("SELECT role_id, role_code, role_name FROM Roles WHERE role_code = #{roleCode}")
//    Role selectRoleByCode(@Param("roleCode") String roleCode);
//
//    /**
//     * 在用户-角色关联表中插入记录
//     * @param userId 用户ID
//     * @param roleId 角色ID
//     *
//     * 建立用户和角色的多对多关系
//     */
//    @Insert("INSERT INTO User_Role (user_id, role_id) VALUES (#{userId}, #{roleId})")
//    int insertUserRole(@Param("userId") int userId, @Param("roleId") int roleId);
//
//    /**
//     * 根据用户名查询用户基本信息
//     * @param username 用户名
//     * @return 用户对象（不包含角色信息），如果不存在则返回null
//     *
//     * 注意：这里只查询登录验证需要的基本字段
//     */
//    @Select("SELECT user_id, username, password FROM Users WHERE username = #{username}")
//    user selectByUsername(@Param("username") String username);
//
//    /**
//     * 查询指定用户的所有角色
//     * @param userId 用户ID
//     * @return 角色列表
//     *
//     * 使用JOIN查询用户-角色关联表和角色表
//     */
//    @Select("SELECT r.role_id, r.role_code, r.role_name " +
//            "FROM Roles r JOIN User_Role ur ON r.role_id = ur.role_id " +
//            "WHERE ur.user_id = #{userId}")
//    List<Role> selectRolesByUserId(@Param("userId") int userId);
//
//}
