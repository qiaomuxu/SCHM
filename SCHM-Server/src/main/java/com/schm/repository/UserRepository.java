package com.schm.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schm.entity.User;
import com.schm.enums.UserType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface UserRepository extends BaseMapper<User> {
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND user_type = #{userType}")
    User findByUsernameAndUserType(String username, UserType userType);

    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT * FROM sys_user WHERE phone = #{phone} AND user_type = #{userType}")
    User findByPhoneAndUserType(String phone, UserType userType);

    @Select("SELECT * FROM sys_user WHERE openid = #{openid}")
    User findByOpenid(String openid);

    @Select("SELECT * FROM sys_user WHERE user_type = 'STUDENT'")
    List<User> findAllStudents();

    @Select("SELECT COUNT(*) FROM sys_user WHERE user_type = 'STUDENT'")
    Long countStudents();
}
