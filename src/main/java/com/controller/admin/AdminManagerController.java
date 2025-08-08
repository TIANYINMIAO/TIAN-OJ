package com.controller.admin;

import com.config.Result;
import com.dto.AdminDto;
import com.dto.UserDto;
import com.mapper.AdminMapper;
import com.pojo.Admin;
import com.pojo.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.service.admin.AdminManagerService;
import java.util.List;
import com.service.user.UserManageService;
import com.dto.ConvertAdminToUserRequest;
@RestController
@RequestMapping("/gcs")
@Slf4j
@Validated
public class AdminManagerController {

    /**
     * 查询所有管理员
     * 需要有READ权限
     * @return 管理员列表
     */

    @Autowired
    private AdminManagerService adminManageService;
    @Autowired
    private UserManageService userManageService;
    @Autowired
    private AdminMapper adminMapper;
    @Autowired
    private AdminManagerService adminManagerService;

    @PreAuthorize("hasAuthority('ADMIN_READ')")

    @GetMapping("/selectAllAdmin")
    public Result selectAllAdmin() {
        //查询所有管理员
        log.info("查询所有管理员");
        List<AdminDto> admins = adminManageService.selectAllAdmin();
        return Result.success(admins);
    }


    /**
     * 请求该管理员信息
     * 需要有WRITE权限
     * @param id 用户ID
     * @return 用户信息
     */
    @PreAuthorize("hasAuthority('ADMIN_READ')")
    @GetMapping("/getadmin/{id}")
    public Result getAdmin(@PathVariable Integer id) {
        log.info("查询管理员信息，管理员ID: {}", id);
        Admin admin = adminManageService.selectAdminPartialInfoById(id);
        return Result.success(admin);
    }

    //TODO: 2022/11/22 16:20
    /**
     * 修改管理员信息
     * 需要有WRITE权限
     * @param admin 用户信息
     * @return 修改结果
//     */
    @PreAuthorize("hasAuthority('ADMIN_UPDATE')")
    @PostMapping("/fixadmin")
    public Result fixUser(@RequestBody Admin admin) {

        log.info("修改用户信息，用户ID: {}", admin.getAdminId());
        int rs = adminManageService.updateAdmin(admin);
        // 返回成功结果
        if (rs == 0) {
            log.error("用户信息修改失败，用户ID: {}", admin.getAdminId());
            return Result.error("用户信息修改失败");
        }
        return Result.success("用户信息修改成功");
    }

    /**
     * 添加管理员(用户转换)
     * 需要有WRITE权限
     * @param
     * @return 添加结果
     */
    @PreAuthorize("hasAuthority('ADMIN_UPDATE')")
    @PostMapping("/addadmin")
    public Result addAdmin(@RequestBody User user) {
        log.info("添加管理员，用户ID: {}", user.getUserId());
        log.info("添加管理员: {}", user.getUsername());
        int rs = adminManageService.insertAdmin(user);
        log.info("添加管理员: {}", user.getUsername());
        if (rs == 0) {
            log.error("添加管理员失败，用户ID: {}", user.getUserId());
            return Result.error("添加管理员失败");
        }
        //插入成功后从user表中删除该用户
        int i = userManageService.deleteUser(user.getStudentId());
        if (i > 0) {
            return Result.success("添加管理员成功");
        }
        return Result.error("用户转换失败");
    }

    /**
     * 管理员转用户
     * 需要有WRITE权限
     * @param request 转换请求
     * @return 转换结果
     */
    @PreAuthorize("hasAuthority('ADMIN_UPDATE')")
    @PostMapping("/convertAdminToUser")
    public Result convertAdminToUser(@RequestBody ConvertAdminToUserRequest request) {
        log.info("管理员转用户，管理员ID: {}", request.getAdminId());
        return adminManageService.convertAdminToUser(request);
    }

    /**
     * 删除管理员
     * 需要有ADMIN_DELETE权限
     * @param adminId 管理员ID
     * @return 删除结果
     */
    @PreAuthorize("hasAuthority('ADMIN_DELETE')")
    @DeleteMapping("/deleteAdmin/{adminId}")
    public Result deleteAdmin(@PathVariable Integer adminId) {
        log.info("删除管理员，管理员ID: {}", adminId);


        return adminManagerService.deleteAdmin(adminId);
    }


}



