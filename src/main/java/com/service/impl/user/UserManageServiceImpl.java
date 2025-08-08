package com.service.impl.user;

import com.config.Result;
import com.dto.UserDto;
import com.mapper.UserMapper;
import com.pojo.User;
import com.service.user.UserManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class UserManageServiceImpl implements UserManageService {

    @Autowired
    private UserMapper userMapper;

    /**
     * * 查询所有用户
     * 
     * @return 用户列表
     */
    @Override
    public List<UserDto> selectAllUser() {
        List<UserDto> all = userMapper.findAll();
        return all;
    }

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @Override
    public User selectUserById(String id) {
        User byStudentId = userMapper.findByStudentId(id);

        return byStudentId;
    }

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     * @return 修改结果
     */
    @Override
    public int updateUser(User user) {
        log.info("更新用户信息，用户ID: {}", user.getStudentId());
        //根据用户id修改数据
        int i = userMapper.updateUser(user);
        log.info("更新用户信息，结果: {}", i);
        return i;
    }

    @Override
    @Transactional
    public int deleteUser(String id) {
        log.info("删除用户信息，用户ID: {}", id);

        // 1. 先查询用户ID
        Integer userId = userMapper.findUserIdByStudentId(id);
        if (userId == null) {
            log.warn("用户不存在: {}", id);
            return 0;
        }

        try {
            // 2. 按正确顺序删除关联数据

            // 删除角色关联（有CASCADE，但为了明确性还是手动删除）
            userMapper.deleteUserRoles(userId);

            // 处理评论的自引用约束
            userMapper.updateOrphanComments(userId);  // 解除孤儿评论的父子关系
            userMapper.deleteUserComments(userId);    // 删除用户所有评论

            // 删除用户帖子（会级联删除帖子的评论）
            userMapper.deleteUserPosts(userId);

            // 删除提交记录
            userMapper.deleteUserSubmissions(userId);

            // 删除日志记录（重要：这是导致外键约束错误的原因）
            userMapper.deleteUserOperationLogs(userId);  // 删除操作日志
            userMapper.deleteUserLoginLogs(userId);      // 删除登录日志

            // 3. 最后删除用户
            int result = userMapper.hardDeleteUserById(userId);

            log.info("删除用户信息成功，用户ID: {}", id);
            return result;

        } catch (Exception e) {
            log.error("删除用户失败，用户ID: {}, 错误: {}", id, e.getMessage());
            throw new RuntimeException("删除用户失败: " + e.getMessage());
        }
    }

    @Override
    public int insertUser(User user) {
        // 1. 插入用户记录


        int insertResult = userMapper.insertUser(user);
        if (insertResult <= 0) {
            log.error("插入用户失败");
            return 0;
        }
        log.info("用户创建成功，用户ID: {}", user.getUserId());

        // 5. 为新用户分配默认学生角色（）
        userMapper.insertUserRole(user.getUserId(), 4);
        log.info("为用户分配默认角色成功");
        return insertResult;
    }


}
