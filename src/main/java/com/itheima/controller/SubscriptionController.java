package com.itheima.controller;

import com.itheima.pojo.Result;
import com.itheima.service.SubscriptionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/subscription")
public class SubscriptionController {

    @Autowired
    private SubscriptionService subscriptionService;

    // 1. 关注歌手 (POST /api/subscription/subscribe?aid=5)
    @PostMapping("/subscribe")
    public Result subscribe(@RequestParam Integer aid, HttpServletRequest request) {
        Integer uid = (Integer) request.getAttribute("uid");
        if (uid == null) return Result.error("NOT_LOGIN");

        subscriptionService.subscribe(uid, aid);
        return Result.success("关注成功");
    }

    // 2. 取消关注 (DELETE /api/subscription/unsubscribe?aid=5)
    @DeleteMapping("/unsubscribe")
    public Result unsubscribe(@RequestParam Integer aid, HttpServletRequest request) {
        Integer uid = (Integer) request.getAttribute("uid");
        if (uid == null) return Result.error("NOT_LOGIN");

        subscriptionService.unsubscribe(uid, aid);
        return Result.success("已取消关注");
    }

    // 3. 检查关注状态 (GET /api/subscription/check?aid=5)
    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Integer aid, HttpServletRequest request) {
        Integer uid = (Integer) request.getAttribute("uid");
        if (uid == null) return Result.error("NOT_LOGIN");

        boolean status = subscriptionService.isSubscribed(uid, aid);
        return Result.success(status);
    }

    // 4. 获取当前用户的所有关注 (GET /api/subscription/list)
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getMySubscriptions(HttpServletRequest request) {
        Integer uid = (Integer) request.getAttribute("uid");
        if (uid == null) return Result.error("NOT_LOGIN");

        List<Map<String, Object>> list = subscriptionService.getMySubscriptions(uid);
        return Result.success(list);
    }
}