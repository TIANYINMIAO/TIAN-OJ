//package com.mapper;
//
//import com.pojo.user;
//import org.apache.ibatis.annotations.Mapper;
//import org.apache.ibatis.annotations.Select;
//
//@Mapper
//public interface loginMapper {
//    /**
//     * 用户登录功能
//     * @param userStudentId
//     * @param
//     * @return
//     */
//    @Select("select * from users where student_id=#{userStudentId}")
//     user login(String userStudentId);
//
//    /**
//     * 管理员登录功能
//     * @param userStudentId
//     * @return
//     */
//    @Select("select * from admins where student_id=#{userStudentId}")
//     user adminlogin(String userStudentId);
//}
