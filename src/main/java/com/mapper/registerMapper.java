package com.mapper;

import com.pojo.user;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface registerMapper {
    @Insert("insert into users(student_id,password,user_name,class_name) values(#{studentId},#{password},#{userName},#{className})"
            + " ON DUPLICATE KEY UPDATE password = #{password}")
    int register(user user);

}
