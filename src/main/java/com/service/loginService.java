package com.service;

import com.config.Result;
import com.pojo.user;
import org.springframework.stereotype.Service;

@Service
public interface loginService {

    /**
     * 登录功能
     * @param user
     * @return
     */
    Result login(user user);
}
