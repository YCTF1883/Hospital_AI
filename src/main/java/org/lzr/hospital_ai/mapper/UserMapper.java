package org.lzr.hospital_ai.mapper;

import org.apache.ibatis.annotations.*;
import org.lzr.hospital_ai.entity.User;
import java.util.List;

@Mapper
public interface UserMapper {


    // 登录查询
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND password = #{password}")
    User login(@Param("username") String username, @Param("password") String password);

    // 根据用户名查询（用于注册时检查用户名是否已存在）
    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    // 根据ID查询用户
    @Select("SELECT * FROM sys_user WHERE id = #{id}")
    User findById(@Param("id") Long id);

    // 插入新用户
    @Insert("INSERT INTO sys_user(username, password, real_name, role, phone, gender) " +
            "VALUES(#{username}, #{password}, #{realName}, #{role}, #{phone}, #{gender})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    // 获取所有用户
    @Select("SELECT * FROM sys_user")
    List<User> findAll();

    // 修改用户信息 (满足"改"的要求)
    @Update("UPDATE sys_user SET real_name=#{realName}, phone=#{phone}, gender=#{gender} WHERE id=#{id}")
    int updateUserInfo(User user);

    // 删除用户
    @Delete("DELETE FROM sys_user WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}