package com.itheima.service.impl;

import com.itheima.mapper.PlaylistMapper;
import com.itheima.mapper.UserMapper;
import com.itheima.pojo.Playlist;
import com.itheima.pojo.Result;
import com.itheima.pojo.User;
import com.itheima.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PlaylistMapper playlistMapper;

    @Override
    @Transactional // 开启事务，保证用户信息和初始歌单同时创建成功
    public void register(User user) {
        // 1. 保存用户到数据库
        user.setRole(0);
        userMapper.insert(user);

        // 2. 为该用户创建一个默认的“我喜欢的音乐”歌单
        Playlist favoriteList = new Playlist();
        favoriteList.setUid(user.getUid());
        favoriteList.setName("我喜欢的音乐");
        favoriteList.setType(0); // 0 代表“喜欢”类型
        favoriteList.setDescription("默认收藏歌单");
        playlistMapper.insert(favoriteList);
    }

    @Override
    public User login(User user) {
        // 1. 根据用户名查询数据库
        User dbUser = userMapper.getByUsername(user.getUsername());

        // 2. 比对密码
        if (dbUser != null && dbUser.getPassword().equals(user.getPassword())) {
            // 登录成功，为了安全，将密码设为 null 再返回给 Controller
            dbUser.setPassword(null);
            return dbUser;
        }

        // 登录失败
        return null;
    }

    @Override
    public User getById(Integer uid) {
        return userMapper.getById(uid);
    }

    @Override
    public void update(User user) {
        userMapper.update(user);
    }

    @Override
    public void updateNickname(String nickname, Integer uid) {
        userMapper.updateNickname(nickname, uid);
    }

    @Override
    public Result updatePassword(Integer uid, String oldPassword, String newPassword) {
        // 1. 获取数据库中的原密码
        String dbPassword = userMapper.getPasswordById(uid);

        // 2. 校验旧密码是否匹配
        if (!dbPassword.equals(oldPassword)) {
            return Result.error("旧密码错误");
        }

        // 3. 执行更新
        userMapper.updatePassword(newPassword, uid);
        return Result.success(null);
    }
}