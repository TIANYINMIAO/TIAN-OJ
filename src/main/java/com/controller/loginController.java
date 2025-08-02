//package com.controller;
//
//import com.config.Result;
//import com.pojo.user;
//import com.service.loginService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
///**
// * 登录功能
// */
//@RestController
//@Slf4j
//@RequestMapping("/gcs")//攻城狮
//public class loginController {
//    @Autowired
//    private loginService loginService;
//    @PostMapping("/user/login")
//    /**
//     * 学生登录
//     * @param user 用户信息
//     * @return 登录结果
//     */
//    public Result studentlogin(@RequestBody user user) {
//        log.info("用户登录信息：{}", user.getStudentId());
//        //查询数据库（学号，密码）并返回登录结果
//        return loginService.studentlogin(user);
//    }
//    @PostMapping("/admin/login")
//    /**
//     * 管理员登录
//     * @param user 用户信息
//     * @return 登录结果
//     */
//    public Result adminlogin(@RequestBody user user) {
//        log.info("管理员登录信息：{}", user.getStudentId());
//        //查询数据库（）并返回登录结果
//        return loginService.adminlogin(user);
//    }
//}
