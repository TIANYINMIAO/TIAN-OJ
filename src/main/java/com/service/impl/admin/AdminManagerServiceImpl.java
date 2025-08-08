package com.service.impl.admin;

import com.config.Result;
import com.dto.AdminDto;
import com.dto.ConvertAdminToUserRequest;
import com.dto.UserDto;
import com.pojo.Admin;
import com.pojo.User;
import com.service.admin.AdminManagerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.mapper.AdminMapper;
import com.mapper.UserMapper;
import java.util.Date;
import java.util.List;
import com.mapper.UserMapper;
import com.mapper.RoleMapper;
import com.pojo.Role;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class AdminManagerServiceImpl implements AdminManagerService {

    /**
     * 查询所有管理员
     * 需要有READ权限
     * @return 管理员列表
     */

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private UserMapper userMapper;
    @Override
    public List<AdminDto> selectAllAdmin() {
        List<AdminDto> allAmind = adminMapper.findAllAmind();
        return allAmind;
    }
    /**
     * 根据id查询管理员
     * 需要有READ权限
     * @param id
     * @return
     */
    @Override
    public Admin selectAdminPartialInfoById(Integer id) {

        log.info("查询管理员信息，管理员ID: {}", id);
        Admin byStudentId = adminMapper.selectAdminPartialInfoById(id);
        return byStudentId;
    }

    /**
     * 修改管理员信息
     * 需要有WRITE权限
     * @param admin
     * @return
     */
    @Override
    public int updateAdmin(Admin admin) {
        int count = adminMapper.updateAdmin(admin);
        return count;
    }

    /**
     * 添加管理员(用户转换)
     * 需要有WRITE权限
     * @param
     * @return 添加结果
     */
    @Override
    public int insertAdmin(User user) {
        Admin admin = new Admin();
        admin.setAdminCode(user.getStudentId());
        admin.setName(user.getUsername());
        admin.setUsername(user.getUsername());
        admin.setStatus(user.getStatus());
        admin.setDepartment(user.getClassName());
       // admin.getStatus();
        admin.setPassword(user.getPassword());
        int count = adminMapper.insertAdmin(admin);
        return count;
    }

    /**
     * 管理员转用户
     * 需要有WRITE权限
     * @return 转换结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result convertAdminToUser(ConvertAdminToUserRequest request) {
        try {
            log.info("开始管理员转用户，管理员ID: {}", request.getAdminId());

            // 1. 根据管理员ID查询管理员信息
            Admin admin = adminMapper.findByAdminId(request.getAdminId());
            if (admin == null) {
                log.error("管理员不存在，ID: {}", request.getAdminId());
                return Result.error("管理员不存在");
            }

            // 2. 检查学号是否已存在于用户表中
            User existingUser = userMapper.findByStudentId(admin.getAdminCode());
            if (existingUser != null) {
                log.error("学号已存在于用户表中: {}", admin.getAdminCode());
                return Result.error("学号 " + admin.getAdminCode() + " 已存在于用户表中，无法转换");
            }

            // 3. 创建用户对象
            User newUser = new User();
            newUser.setStudentId(admin.getAdminCode());
            newUser.setUsername(admin.getUsername());
            newUser.setClassName(admin.getDepartment());
            // 如果请求中有新密码，使用新密码，否则保持原密码
            if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
                newUser.setPassword(request.getPassword());
            } else {
                newUser.setPassword(admin.getPassword());
            }
            newUser.setEmail(admin.getEmail());
            newUser.setName(admin.getName());
           // newUser.setAvatar(admin.getAvatar());
            newUser.setPhone(admin.getPhone());
            newUser.setStatus(admin.getStatus());

            // 4. 插入用户记录
            int insertResult = userMapper.insertUser(newUser);
            if (insertResult <= 0) {
                log.error("插入用户失败");
                return Result.error("创建用户失败");
            }
            log.info("用户创建成功，用户ID: {}", newUser.getUserId());

            // 5. 为新用户分配默认学生角色（）
            userMapper.insertUserRole(newUser.getUserId(), 4);
            log.info("为用户分配默认角色成功");

            // 6. 处理外键约束 - 将相关表中的admin_id设为NULL
            log.info("开始处理外键约束");
            adminMapper.updateCommentsAdminIdToNull(admin.getAdminId());
            adminMapper.updateForumPostsAdminIdToNull(admin.getAdminId());
            adminMapper.updateProblemsCreatedByAdminToNull(admin.getAdminId());
            adminMapper.updateOperationLogsAdminIdToNull(admin.getAdminId());
            adminMapper.updateLoginLogsAdminIdToNull(admin.getAdminId());
            log.info("外键约束处理完成");

            // 7. 删除管理员角色关联（admin_roles表有ON DELETE CASCADE，会自动删除）
            adminMapper.deleteAdminRoles(admin.getAdminId());
            log.info("管理员角色关联删除完成");

            // 8. 删除管理员记录
            int deleteResult = adminMapper.deleteAdminById(admin.getAdminId());
            if (deleteResult <= 0) {
                log.error("删除管理员记录失败");
                throw new RuntimeException("删除管理员记录失败");
            }
            log.info("管理员记录删除完成");

            log.info("管理员转换为用户成功，原管理员ID: {}, 新用户ID: {}", admin.getAdminId(), newUser.getUserId());
            return Result.success("管理员转换为用户成功");

        } catch (Exception e) {
            log.error("管理员转换为用户失败，管理员ID: {}", request.getAdminId(), e);
            throw new RuntimeException("管理员转换为用户失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteAdmin(Integer adminId) {
        try {
            // 1. 根据管理员ID查询管理员信息
            Admin admin = adminMapper.findByAdminId(adminId);
            if (admin == null) {
                log.error("管理员不存在，ID: {}", adminId);
                return Result.error("管理员不存在");
            }
            
            // 2. 处理外键约束 - 将相关表中的admin_id设为NULL
            log.info("开始处理外键约束");
            adminMapper.updateCommentsAdminIdToNull(adminId);
            adminMapper.updateForumPostsAdminIdToNull(adminId);
            adminMapper.updateProblemsCreatedByAdminToNull(adminId);
            adminMapper.updateOperationLogsAdminIdToNull(adminId);
            adminMapper.updateLoginLogsAdminIdToNull(adminId);
            log.info("外键约束处理完成");
            
            // 3. 删除管理员角色关联（admin_roles表有ON DELETE CASCADE，会自动删除）
            adminMapper.deleteAdminRoles(adminId);
            log.info("管理员角色关联删除完成");
        
            // 4. 删除管理员记录
            int deleteResult = adminMapper.deleteAdminById(adminId);
            if (deleteResult <= 0) {
                log.error("删除管理员记录失败");
                throw new RuntimeException("删除管理员记录失败");
            }
            log.info("管理员记录删除完成");
            return Result.success("管理员删除成功");
            
        } catch (Exception e) {
            log.error("删除管理员失败，管理员ID: {}", adminId, e);
            throw new RuntimeException("删除管理员失败: " + e.getMessage());
        }
    }
}
