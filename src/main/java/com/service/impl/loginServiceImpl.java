//package com.service.impl;
//
//import com.config.Codes;
//import com.config.LoginResponse;
//import com.config.Result;
//import com.mapper.loginMapper;
//import com.pojo.user;
//import com.service.loginService;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.SignatureAlgorithm;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.*;
//import com.util.JwtUtil;
//import static com.config.Codes.SECRET_KEY;
//
//@Service
//@Slf4j
//public class loginServiceImpl implements loginService {
//    /**
//     * 学生登录
//     *
//     * @param user
//     * @return
//     */
//    @Autowired
//    private loginMapper loginMapper;
//
//    @Autowired
//    private JwtUtil jwtUtil;
//
//    @Override
//    public Result studentlogin(user user) {
//        //调用数据库
//        user u = loginMapper.login(user.getStudentId());
//        //判断用户是否存在
//        if (u == null) {
//            //用户不存在
//            log.info("用户不存在：{}", user.getStudentId());
//            return Result.error(Codes.ERROR_2);
//        }
//        if (u.getPassword().equals(user.getPassword())) {
//            //登录成功
//            log.info("用户登陆成功：{}", user.getStudentId());
//            List<String> roles = Arrays.asList("STUDENT"); // 学生只有学生角色
//
//            String token = jwtUtil.generateToken(user.getStudentId(), roles);
//
//            Map<String, Object> res = new HashMap<>();
//            res.put("token", token);
//            res.put("userType", "STUDENT");
//            res.put("roles", roles);
//            log.info("token是：" + token);
//            // 构造登录响应对象
//            LoginResponse response = new LoginResponse(token, user.getUserName(), user.getStudentId());
//            log.info("登录响应：{}", response);
//            return Result.success(response);
//        }
//        //用户被禁用
//        if (u.getStatus() == 0) {
//            log.info("用户被禁用：{}", user.getStudentId());
//            return Result.error(Codes.ERROR_3);
//        }
//        //密码错误
//        return Result.error(Codes.ERROR_5);
//    }
//
//    /**
//     * 管理员登录
//     * @param user
//     * @return
//     */
//    @Override
//    public Result adminlogin(user user) {
//        //调用数据库
//        user u = loginMapper.adminlogin(user.getStudentId());
//        //判断用户是否存在
//        if (u == null) {
//            //用户不存在
//            log.info("用户不存在：{}", user.getStudentId());
//            return Result.error(Codes.ERROR_2);
//        }
//        if (u.getPassword().equals(user.getPassword())) {
//            //登录成功
//            log.info("用户登陆成功：{}", user.getStudentId());
//            List<String> roles = Arrays.asList("ADMIN"); // 学生只有学生角色
//
//            String token = jwtUtil.generateToken(user.getStudentId(), roles);
//
//            Map<String, Object> res = new HashMap<>();
//            res.put("token", token);
//            res.put("userType", "ADMIN");
//            res.put("roles", roles);
//            log.info("token是：" + token);
//            // 构造登录响应对象
//            LoginResponse response = new LoginResponse(token, user.getUserName(), user.getStudentId());
//            log.info("登录响应：{}", response);
//            return Result.success(response);
//        }
//        //用户被禁用
//        if (u.getStatus() == 0) {
//            log.info("用户被禁用：{}", user.getStudentId());
//            return Result.error(Codes.ERROR_3);
//        }
//        //密码错误
//        return Result.error(Codes.ERROR_5);
//    }
//}