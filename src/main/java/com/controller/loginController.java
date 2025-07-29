package com.controller;

import com.pojo.user;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.service.loginService;
import com.config.Result;
/**
 * 登录功能
 */
@RestController
@Slf4j
@RequestMapping("/gcs")//攻城狮
public class loginController {
    @Autowired
    private loginService loginService;
    @PostMapping("/login")
    public Result login(@RequestBody user user) {
        log.info("用户登录信息：{}", user.getStudentId());
        //查询数据库（学号，密码）并返回登录结果
        return loginService.login(user);
    }
}
