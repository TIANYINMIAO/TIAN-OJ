package com.service.admin;

import com.config.Result;
import com.dto.AdminDto;
import com.dto.ConvertAdminToUserRequest;
import com.dto.UserDto;
import com.pojo.Admin;
import com.pojo.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface AdminManagerService {


    /**
     * 查询所有管理员
     * 需要有READ权限
     * @return 管理员列表
     */

    List<AdminDto> selectAllAdmin();

    /**
     * 根据id查询管理员
     * 需要有READ权限
     * @param id
     * @return
     */
    Admin selectAdminPartialInfoById(Integer id);

    /**
     * 修改管理员信息
     * 需要有WRITE权限
     * @param admin 管理员信息
     * @return 修改结果
     */
    int updateAdmin(Admin admin);
    /**
     * 添加管理员(用户转换)
     * 需要有WRITE权限
     * @param
     * @return 添加结果
     */
    int insertAdmin(User user);

    /**
     * 管理员转用户
     * 需要有WRITE权限
     * @param request 转换请求
     */
    Result convertAdminToUser(ConvertAdminToUserRequest request);

    /**
     * 删除管理员
     * 需要有WRITE权限
     * @param id 管理员ID
     * @return 删除结果
     */
    Result deleteAdmin(Integer id);
}
