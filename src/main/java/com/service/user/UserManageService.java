package com.service.user;

import com.dto.UserDto;
import com.pojo.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserManageService {

    /**
     * 查询所有用户
     *
     * @return 用户列表
     */
    public List<UserDto> selectAllUser();

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    User selectUserById(String id);

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     * @return 修改结果
     */
    int updateUser(User user);

    /**
     * 删除用户信息
     * 需要有DELETE权限
     * @param id 用户ID
     * @return 删除结果
     */
    int deleteUser(String id);

    /**
     * 添加用户
     * 需要有CREATE权限
     * @param user 用户信息
     * @return 添加结果
     */
    int insertUser(User user);
}
