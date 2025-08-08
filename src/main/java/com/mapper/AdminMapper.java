package com.mapper;

import com.dto.AdminDto;
import com.dto.UserDto;
import com.pojo.Admin;
import com.pojo.Role;
import com.pojo.Permission;
import com.pojo.User;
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


    /**
     * 查询所有管理员用户
     * @return 管理员用户列表
     */
    @Select("SELECT admin_id AS adminId, username, name, status, department FROM admins ")
    List<AdminDto> findAllAmind();


    /**
     * 根据主键ID查询管理员的部分信息
     * @param id 管理员的主键ID (admin_id)
     * @return 包含部分信息的 Admin 对象
     */
    @Select("SELECT " +
            "    admin_id, admin_code, username, password, name, status " +
            "FROM " +
            "    admins " +
            "WHERE " +
            "    admin_id = #{id}")
    Admin selectAdminPartialInfoById(@Param("id") Integer id);

    /**
     * 更新管理员信息
     * @param admin 包含管理员信息的 Admin 对象
     * @return 更新结果
     */
    @Update("UPDATE admins SET " +
            "    username = #{username}, password = #{password}, name = #{name}, status = #{status} " +
            "WHERE " +
            "    admin_id = #{adminId}")
    int updateAdmin(Admin admin);

    /**
     * 插入新管理员（从用户转换）
     * @param admin 管理员对象
     * @return 影响的行数
     */
    @Insert("INSERT INTO admins (admin_code, username, password, name, " +
            "status, created_at, updated_at, department) " +
            "VALUES (#{adminCode}, #{username}, #{password}, #{name}," +
            "#{status}, NOW(), NOW(), #{department})")
    @Options(useGeneratedKeys = true, keyProperty = "adminId")
    int insertAdmin(Admin admin);

    /**
     * 为管理员分配角色
     * @param adminId 管理员ID
     * @param roleId 角色ID
     * @return 影响的行数
     */
    @Insert("INSERT INTO admin_roles (admin_id, role_id) VALUES (#{adminId}, #{roleId})")
    int insertAdminRole(@Param("adminId") Integer adminId, @Param("roleId") Integer roleId);

    /**
     * 检查管理员编号是否已存在
     * @param adminCode 管理员编号
     * @return 存在返回true，不存在返回false
     */
    @Select("SELECT COUNT(*) > 0 FROM admins WHERE admin_code = #{adminCode}")
    boolean existsByAdminCode(@Param("adminCode") String adminCode);

    /**
     * 删除管理员角色关联
     * @param adminId 管理员ID
     * @return 影响的行数
     */
    @Delete("DELETE FROM admin_roles WHERE admin_id = #{adminId}")
    int deleteAdminRoles(@Param("adminId") Integer adminId);

    /**
     * 删除管理员记录
     * @param adminId 管理员ID
     * @return 影响的行数
     */
    @Delete("DELETE FROM admins WHERE admin_id = #{adminId}")
    int deleteAdminById(@Param("adminId") Integer adminId);

    /**
     * 根据管理员ID查询管理员完整信息
     * @param adminId 管理员ID
     * @return 管理员对象
     */
    @Select("SELECT * FROM admins WHERE admin_id = #{adminId}")
    Admin findByAdminId(@Param("adminId") Integer adminId);


/**
 * 处理管理员转用户时的外键约束 - 将相关表中的admin_id设为NULL
 */

    /**
     * 更新评论表中的管理员ID为NULL
     * @param adminId 管理员ID
     * @return 影响的行数
     */
    @Update("UPDATE comments SET admin_id = NULL WHERE admin_id = #{adminId}")
    int updateCommentsAdminIdToNull(@Param("adminId") Integer adminId);

    /**
     * 更新论坛帖子表中的管理员ID为NULL
     * @param adminId 管理员ID
     * @return 影响的行数
     */
    @Update("UPDATE forum_posts SET admin_id = NULL WHERE admin_id = #{adminId}")
    int updateForumPostsAdminIdToNull(@Param("adminId") Integer adminId);

    /**
     * 更新题目表中的创建者管理员ID为NULL
     * @param adminId 管理员ID
     * @return 影响的行数
     */
    @Update("UPDATE problems SET created_by_admin = NULL WHERE created_by_admin = #{adminId}")
    int updateProblemsCreatedByAdminToNull(@Param("adminId") Integer adminId);

    /**
     * 更新操作日志表中的管理员ID为NULL
     * @param adminId 管理员ID
     * @return 影响的行数
     */
    @Update("UPDATE operation_logs SET admin_id = NULL WHERE admin_id = #{adminId}")
    int updateOperationLogsAdminIdToNull(@Param("adminId") Integer adminId);

    /**
     * 更新登录日志表中的管理员ID为NULL
     * @param adminId 管理员ID
     * @return 影响的行数
     */
    @Update("UPDATE login_logs SET admin_id = NULL WHERE admin_id = #{adminId}")
    int updateLoginLogsAdminIdToNull(@Param("adminId") Integer adminId);

}


 