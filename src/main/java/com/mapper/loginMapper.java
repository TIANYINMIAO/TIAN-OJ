package com.mapper;

import com.pojo.user;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface loginMapper {
    /**
     * 登录功能
     * @param userStudentId
     * @param
     * @return
     */
    @Select("select * from users where student_id=#{userStudentId}")
     user login(String userStudentId);
}
