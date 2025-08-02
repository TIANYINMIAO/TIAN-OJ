//package com.service.impl;
//
//import com.config.Codes;
//import com.config.Result;
//import com.mapper.loginMapper;
//import com.mapper.registerMapper;
//import com.pojo.Role;
//import com.pojo.user;
//import com.service.registerService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import com.mapper.registerMapper;
//@Service
//@Slf4j
//public class registerServiceImpl implements registerService {
//
//    @Autowired
//    private registerMapper registerMapper;
//    @Autowired
//    private loginMapper loginMapper;
//
//    @Autowired
//    private registerMapper userMapper;
//    @Override
//    public Result register(user user) {
//        //查询数据库，是否已注册
//        user u = loginMapper.login(user.getStudentId());
//        if (u != null) {
//            //用户已存在
//            log.info("用户已存在：{}", user.getUserName());
//            return Result.error(Codes.ERROR_6);
//        }
//        else {
//            //用户不存在,进行注册
//            // 将用户信息插入数据库
//            user uu = userMapper.insertUser(user);
//
//            // 为新用户分配默认角色"USER"
//            Role userRole = userMapper.selectRoleByCode("STUDENT");
//            if (userRole == null) {
//                throw new RuntimeException("系统错误：默认角色 USER 不存在，请联系管理员");
//            }
//
//            // 在用户-角色关联表中插入记录
//            int result =  userMapper.insertUserRole(uu.getUserId(), userRole.getRoleId());
//
//            //int result = registerMapper.register(user);
//            if (result > 0) {
//                log.info("用户注册成功：{}", user.getUserName());
//                //注册成功
//                return Result.success(Codes.SUCCESS);
//            } else {
//                //注册失败
//                return Result.error(Codes.ERROR_1);
//            }
//        }
//
//    }
//}