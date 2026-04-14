package com.itheima.controller;

import com.itheima.pojo.Result;
import com.itheima.pojo.User;
import com.itheima.service.UserService;
import com.itheima.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import jakarta.servlet.http.HttpServletRequest;
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate; // 注入 Redis 模板

    /**
     * 用户登录：成功则返回 JWT Token，并存入 Redis 实现单点登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        // 1. 创建 User 对象并手动设置属性（解决构造函数参数报错问题）
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);

        // 2. 调用 Service 进行登录校验
        User loginUser = userService.login(user);

        if (loginUser != null) {
            // 3. 准备 JWT 载荷
            Map<String, Object> claims = new HashMap<>();
            claims.put("uid", loginUser.getUid());
            claims.put("username", loginUser.getUsername());
            claims.put("role", loginUser.getRole());

            // 4. 生成令牌
            String token = JwtUtils.generateJwt(claims);

            // 5. 【关键：实现单点登录】
            // 以 "user:login:uid" 为 key，将 token 存入 Redis
            // 下次同一账号登录时，新 token 会覆盖这里的旧 token
            stringRedisTemplate.opsForValue().set(
                    "user:login:" + loginUser.getUid(),
                    token,
                    24, TimeUnit.HOURS
            );

            // 6. 组装返回数据
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("token", token);
            loginUser.setPassword(null); // 安全起见，隐藏密码
            responseData.put("user", loginUser);

            return Result.success(responseData);
        }

        return Result.error("用户名或密码错误");
    }
    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result logout(HttpServletRequest request) {
        // 从拦截器存入的 request 域中获取 uid
        Object uid = request.getAttribute("uid");
        if (uid != null) {
            // 删除 Redis 中的 token 记录
            stringRedisTemplate.delete("user:login:" + uid);
        }
        return Result.success("退出成功");
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result register(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        if (username == null || password == null) {
            return Result.error("参数不完整");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setNickname("新用户_" + username);

        try {
            userService.register(user);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error("注册失败：用户名已存在");
        }
    }

    /**
     * 获取个人资料 (受拦截器保护)
     */
    @GetMapping("/info/{uid}")
    public Result getInfo(@PathVariable Integer uid) {
        User user = userService.getById(uid);
        if (user != null) {
            user.setPassword(null);
            return Result.success(user);
        }
        return Result.error("未找到该用户");
    }

    /**
     * 修改用户昵称
     * 接收 JSON: {"nickname": "新名字", "uid": 2}
     */
    @PutMapping("/updateNickname")
    public Result updateNickname(@RequestBody Map<String, Object> params) {
        String nickname = (String) params.get("nickname");
        Integer uid = (Integer) params.get("uid");

        // 1. 参数校验
        if (nickname == null || nickname.trim().isEmpty()) {
            return Result.error("昵称不能为空");
        }
        if (uid == null) {
            return Result.error("用户ID异常");
        }

        // 2. 调用 Service 修改
        try {
            userService.updateNickname(nickname, uid);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error("修改失败，昵称可能已被占用");
        }
    }

    /**
     * 修改密码
     * 请求体 JSON: {"uid": 2, "oldPassword": "123", "newPassword": "456"}
     */
    @PutMapping("/updatePassword")
    public Result updatePassword(@RequestBody Map<String, String> params) {
        String uidStr = String.valueOf(params.get("uid"));
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");

        // 1. 非空校验
        if (!StringUtils.hasLength(oldPassword) || !StringUtils.hasLength(newPassword)) {
            return Result.error("密码不能为空");
        }

        Integer uid = Integer.parseInt(uidStr);

        // 2. 调用 Service 执行修改逻辑
        Result result = userService.updatePassword(uid, oldPassword, newPassword);

        // 3. 【核心修复】判断业务执行结果
        // 如果 Service 层返回的是成功（code 为 1），则清理 Redis
        if (result != null && result.getCode() == 1) {
            // 删除 Redis 中的 Token，强制旧会话失效
            stringRedisTemplate.delete("user:login:" + uid);
            // 这里可以返回一个新的 Result，提示用户需要重新登录
            return Result.success("密码修改成功，请重新登录");
        }

        // 如果修改失败（如原密码错误），直接返回 Service 层的错误信息
        return result;
    }
}