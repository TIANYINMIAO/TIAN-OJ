package com.service.impl;

import com.config.Codes;
import com.config.Result;
import com.mapper.loginMapper;
import com.mapper.registerMapper;
import com.pojo.user;
import com.service.registerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class registerServiceImpl implements registerService {

    @Autowired
    private registerMapper registerMapper;
    @Autowired
    private com.mapper.loginMapper loginMapper;
    @Override
    public Result register(user user) {
        //查询数据库，是否已注册
        user u = loginMapper.login(user.getStudentId());
        if (u != null) {
            //用户已存在
            log.info("用户已存在：{}", user.getUserName());
            return Result.error(Codes.ERROR_6);
        }
        else {
            //用户不存在,进行注册

            int result = registerMapper.register(user);
            if (result > 0) {
                log.info("用户注册成功：{}", user.getUserName());
                //注册成功
                return Result.success(Codes.SUCCESS);
            } else {
                //注册失败
                return Result.error(Codes.ERROR_1);
            }
        }

    }
}
