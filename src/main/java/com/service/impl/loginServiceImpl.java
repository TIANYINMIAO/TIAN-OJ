package com.service.impl;

import com.config.Codes;
import com.config.LoginResponse;
import com.config.Result;
import com.mapper.loginMapper;
import com.pojo.user;
import com.service.loginService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

import static com.config.Codes.SECRET_KEY;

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
            log.info("用户不存在：{}", user.getStudentId());
            return Result.error(Codes.ERROR_2);
        }
        if(u.getPassword().equals(user.getPassword())){
            //登录成功
            log.info("用户登陆成功：{}", user.getStudentId());
            String token = Jwts.builder()
                    .setSubject(user.getUserName()) // 设置用户名
                    .setIssuedAt(new Date()) // 签发时间
                    .setExpiration(new Date(System.currentTimeMillis() + 72000000)) // 过期时间 120min
                    .signWith(SignatureAlgorithm.HS512, SECRET_KEY) // 使用 HS512 签名算法和密钥
                    .compact();
            log.info("token是："+token);
            // 构造登录响应对象
            LoginResponse response = new LoginResponse(token, user.getUserName(), user.getStudentId());
            System.out.println("登录成功");
            return Result.success(response);
        }
        //用户被禁用
        if(u.getStatus()==0){
            log.info("用户被禁用：{}", user.getStudentId());
            return Result.error(Codes.ERROR_3);
        }
        //密码错误
        return Result.error(Codes.ERROR_5);
    }
}
