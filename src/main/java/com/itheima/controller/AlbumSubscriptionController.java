package com.itheima.controller;

import com.itheima.pojo.Album;
import com.itheima.pojo.Result;
import com.itheima.service.AlbumSubscriptionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/album-subscription")
public class AlbumSubscriptionController {

    @Autowired
    private AlbumSubscriptionService albumSubscriptionService;

    // 1. 订阅专辑 (POST /api/album-subscription/subscribe?alid=10)
    @PostMapping("/subscribe")
    public Result subscribe(@RequestParam Integer alid, HttpServletRequest request) {
        Integer uid = (Integer) request.getAttribute("uid");
        if (uid == null) return Result.error("NOT_LOGIN");

        albumSubscriptionService.subscribe(uid, alid);
        return Result.success("专辑收藏成功");
    }

    // 2. 取消订阅 (DELETE /api/album-subscription/unsubscribe?alid=10)
    @DeleteMapping("/unsubscribe")
    public Result unsubscribe(@RequestParam Integer alid, HttpServletRequest request) {
        Integer uid = (Integer) request.getAttribute("uid");
        if (uid == null) return Result.error("NOT_LOGIN");

        albumSubscriptionService.unsubscribe(uid, alid);
        return Result.success("已取消收藏");
    }

    // 3. 检查状态 (GET /api/album-subscription/check?alid=10)
    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Integer alid, HttpServletRequest request) {
        Integer uid = (Integer) request.getAttribute("uid");
        if (uid == null) return Result.error("NOT_LOGIN");

        boolean status = albumSubscriptionService.isSubscribed(uid, alid);
        return Result.success(status);
    }

    // 4. 获取列表 (GET /api/album-subscription/list)
    @GetMapping("/list")
    public Result<List<Album>> getList(HttpServletRequest request) {
        Integer uid = (Integer) request.getAttribute("uid");
        if (uid == null) return Result.error("NOT_LOGIN");

        List<Album> list = albumSubscriptionService.getMyAlbumSubscriptions(uid);
        return Result.success(list);
    }
}