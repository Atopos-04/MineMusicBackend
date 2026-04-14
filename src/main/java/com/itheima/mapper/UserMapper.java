package com.itheima.mapper;

import com.itheima.pojo.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {

    /**
     * 1. 插入新用户（用于注册）
     * useGeneratedKeys = true: 开启获取自增主键
     * keyProperty = "uid": 将生成的自增ID赋值给 User 对象的 uid 属性
     */
    @Insert("insert into user(username, password, nickname, avatar, create_time, update_time) " +
            "values(#{username}, #{password}, #{nickname}, #{avatar}, now(), now())")
    @Options(useGeneratedKeys = true, keyProperty = "uid")
    void insert(User user);

    /**
     * 2. 根据用户名查询（用于登录校验和查重）
     */
    @Select("select * from user where username = #{username}")
    User getByUsername(String username);

    /**
     * 3. 根据唯一UID查询（用于获取个人资料）
     */
    @Select("select uid, username, nickname, avatar, create_time, update_time from user where uid = #{uid}")
    User getById(Integer uid);

    /**
     * 4. 更新用户信息（用于修改个人资料）
     * 采用了动态 SQL 的思想，通常在 XML 中更好实现，
     * 注解形式下我们通过 set 语句更新 nickname 和 avatar
     */
    @Update("update user set nickname = #{nickname}, avatar = #{avatar}, update_time = now() where uid = #{uid}")
    void update(User user);

    /**
     * 5. 校验昵称是否已存在（可选，增加系统健壮性）
     */
    @Select("select count(*) from user where nickname = #{nickname}")
    Integer countByNickname(String nickname);

    @Update("update user set nickname = #{nickname}, update_time = now() where uid = #{uid}")
    void updateNickname(@Param("nickname") String nickname, @Param("uid") Integer uid);


    @Select("select password from user where uid = #{uid}")
    String getPasswordById(Integer uid);

    @Update("update user set password = #{newPassword}, update_time = now() where uid = #{uid}")
    void updatePassword(@Param("newPassword") String newPassword, @Param("uid") Integer uid);

    /**
     * 更新用户头像地址
     * 将字段名修改为 avatar，匹配数据库表结构
     */
    @Update("update user set avatar = #{url} where uid = #{uid}")
    void updateAvatar(@Param("url") String url, @Param("uid") Integer uid);
}
