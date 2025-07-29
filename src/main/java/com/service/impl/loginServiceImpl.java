package com.service.impl;

import com.config.Codes;
import com.config.Result;
import com.mapper.loginMapper;
import com.pojo.user;
import com.service.loginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class loginServiceImpl implements loginService {
    /**
     * 登录
     * @param user
     * @return
     */
    @Autowired
    private loginMapper loginMapper;
    @Override
    public Result login(user user) {
        //调用数据库
        user u =loginMapper.login(user.getStudentId());
        //判断用户是否存在
        if(u==null){
            //用户不存在
            return Result.error(Codes.ERROR_2);
        }
        if(u.getPassword().equals(user.getPassword())){
            //登录成功
            log.info("用户登陆成功：{}", user.getStudentId());
            return Result.success(u);
        }
        //密码错误
        return Result.error(Codes.ERROR_5);
    }
}
