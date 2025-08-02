//package com.controller;
//
//import com.config.Result;
//import com.pojo.user;
//import com.service.registerService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@Slf4j
//@RequestMapping("/gcs")//攻城狮
//public class registerController {
//    /**
//     * 学生注册功能
//     * @param user 用户信息
//     * @return 注册结果
//     */
//    @Autowired
//    private registerService registerService;
//    @PostMapping("/user/register")
//    public Result register(@RequestBody user user){
//        return registerService.register(user);
//       // return null;
//    }
//}
