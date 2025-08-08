package com.controller.user;

import com.config.Result;
import com.dto.UserDto;
import com.pojo.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.service.user.UserManageService;
import java.util.List;

@RestController
@RequestMapping("/gcs")
@Slf4j
@Validated
public class UserManageController {
    
    @Autowired
    private UserManageService userManageService;
    
    //TODO: 2022/11/22 16:20
    /**
     * 查询所有用户
     * 需要有READ权限
     * @return 用户列表
     */

    @PreAuthorize("hasAuthority('ADMIN_READ')")
    @GetMapping("/selectAllUser")
    public Result selectAllUser(){
        //查询用户
        log.info("查询所有用户");
        List<UserDto> users = userManageService.selectAllUser();
        return Result.success(users);
    }

    //TODO: 2022/11/22 16:20
    /**
     * 请求该用户信息
     * 需要有WRITE权限
     * @param id 用户ID
     * @return 用户信息
     */
    @PreAuthorize("hasAuthority('USER_READ')")
    @GetMapping("/getuser/{id}")
    public Result getUser(@PathVariable String id) {
        log.info("查询用户信息，用户ID: {}", id);
        User user = userManageService.selectUserById(id);
        return Result.success(user);
    }

    /**
     * 添加用户
     * 需要有WRITE权限
     * @param user 用户信息
     * @return 添加结果
     */
@PreAuthorize("hasAuthority('USER_CREATE')")
    @PostMapping("/addUser")
    public Result addUser(@RequestBody User user) {
        log.info("添加用户信息: {}", user.getStudentId());
        try {
            int result = userManageService.insertUser(user);
            if (result > 0) {
                return Result.success("用户信息添加成功");
            } else {
                return Result.error("用户信息添加失败");
            }
        } catch (Exception e) {
            log.error("添加用户信息失败", e);
            return Result.error("添加用户信息失败: " + e.getMessage());
        }
}

    //TODO: 2022/11/22 16:20
    /**
     * 修改用户信息
     * 需要有WRITE权限
     * @param user 用户信息
     * @return 修改结果
     */
    /**
     * 更新用户信息
     * 需要有UPDATE权限
     * @param user 用户信息
     * @return 更新结果
     */
    @PreAuthorize("hasAuthority('USER_UPDATE')")
    @PostMapping("/updateUser")
    public Result updateUser(@RequestBody User user) {
        log.info("更新用户信息: {}", user.getStudentId());
        try {
            int result = userManageService.updateUser(user);
            if (result > 0) {
                return Result.success("用户信息更新成功");
            } else {
                return Result.error("用户信息更新失败");
            }
        } catch (Exception e) {
            log.error("更新用户信息失败", e);
            return Result.error("更新用户信息失败: " + e.getMessage());
        }
    }
    /**
     * 删除用户信息
     * 需要有DELETE权限
     * @param id 用户ID
     * @return 删除结果
     */
    @PreAuthorize("hasAuthority('USER_DELETE')")
    @DeleteMapping("/deleteUser/{id}")
    public Result deleteUser(@PathVariable String id) {
        log.info("删除用户信息，用户ID: {}", id);
        int i = userManageService.deleteUser(id);
        if (i > 0) {
            return Result.success("用户信息删除成功");
        } else {
            return Result.error("用户信息删除失败");
        }
    }

}
