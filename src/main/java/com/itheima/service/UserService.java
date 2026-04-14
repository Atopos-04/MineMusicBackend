package com.itheima.service;

import com.itheima.pojo.Result;
import com.itheima.pojo.User;

/**
 * 用户业务逻辑接口
 */
public interface UserService {

    /**
     * 用户注册
     * @param user 包含用户名和密码的用户对象
     */
    void register(User user);

    /**
     * 用户登录
     * @param user 包含用户名和密码的用户对象
     * @return 登录成功返回完整用户对象（不含密码），失败返回 null
     */
    User login(User user);

    /**
     * 根据ID查询用户信息
     * @param uid 用户ID
     * @return 用户对象
     */
    User getById(Integer uid);

    /**
     * 更新用户信息
     * @param user 包含要修改内容的实体
     */
    void update(User user);

    void updateNickname(String nickname, Integer uid);

    Result updatePassword(Integer uid, String oldPassword, String newPassword);
}