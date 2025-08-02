package com.mapper;

import com.pojo.Admin;
import com.pojo.Role;
import com.pojo.Permission;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 管理员数据访问层接口
 */
@Mapper
public interface AdminMapper {
    
    /**
     * 根据管理员编号查找管理员
     * @param adminCode 管理员编号
     * @return 管理员对象，不存在则返回null
     */
    @Select("SELECT * FROM admins WHERE admin_code = #{adminCode} AND status = 1")
    Admin findByAdminCode(@Param("adminCode") String adminCode);
    
    /**
     * 根据用户名查找管理员
     * @param username 用户名
     * @return 管理员对象，不存在则返回null
     */
    @Select("SELECT * FROM admins WHERE username = #{username} AND status = 1")
    Admin findByUsername(@Param("username") String username);
    
    /**
     * 根据邮箱查找管理员
     * @param email 邮箱
     * @return 管理员对象，不存在则返回null
     */
    @Select("SELECT * FROM admins WHERE email = #{email} AND status = 1")
    Admin findByEmail(@Param("email") String email);
    
    /**
     * 根据管理员ID查询管理员的所有角色
     * @param adminId 管理员ID
     * @return 角色列表
     */
    @Select("SELECT r.* FROM roles r " +
            "JOIN admin_roles ar ON r.role_id = ar.role_id " +
            "WHERE ar.admin_id = #{adminId}")
    List<Role> findRolesByAdminId(@Param("adminId") Integer adminId);
    
    /**
     * 根据管理员ID查询管理员的所有权限
     * @param adminId 管理员ID
     * @return 权限列表
     */
    @Select("SELECT DISTINCT p.* FROM permissions p " +
            "JOIN role_permissions rp ON p.permission_id = rp.permission_id " +
            "JOIN admin_roles ar ON rp.role_id = ar.role_id " +
            "WHERE ar.admin_id = #{adminId}")
    List<Permission> findPermissionsByAdminId(@Param("adminId") Integer adminId);
}