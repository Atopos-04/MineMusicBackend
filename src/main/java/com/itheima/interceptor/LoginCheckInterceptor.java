package com.itheima.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itheima.pojo.Result;
import com.itheima.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

@Component
public class LoginCheckInterceptor implements HandlerInterceptor {

    @Autowired
    private StringRedisTemplate stringRedisTemplate; // 注入 Redis

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;

        String jwt = request.getHeader("token");
        if (!StringUtils.hasLength(jwt)) {
            return errorResponse(response, "NOT_LOGIN");
        }

        try {
            // 1. 解析解析令牌
            Claims claims = JwtUtils.parseJWT(jwt);
            Object uid = claims.get("uid");

            // 2. 【核心逻辑：校验 Redis 中的 Token】
            // 从 Redis 获取当前用户正确的（最后一次登录的）Token
            String redisToken = stringRedisTemplate.opsForValue().get("user:login:" + uid);

            // 3. 判断 Redis 是否有值 且 与当前请求的 JWT 是否一致
            if (redisToken == null || !redisToken.equals(jwt)) {
                // 如果不一致，说明该账号在别处登录了（Token被覆盖），或者已注销
                return errorResponse(response, "TOKEN_INVALID"); // 提示登录失效或已被踢下线
            }

            request.setAttribute("uid", uid);
            return true;
        } catch (Exception e) {
            return errorResponse(response, "NOT_LOGIN");
        }
    }

    private boolean errorResponse(HttpServletResponse response, String msg) throws Exception {
        Result error = Result.error(msg);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(error));
        return false;
    }
}