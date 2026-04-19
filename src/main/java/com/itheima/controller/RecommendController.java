package com.itheima.controller;

import com.itheima.pojo.Result;
import com.itheima.pojo.Song;
import com.itheima.service.RecommendService;
import com.itheima.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {
    @Autowired
    private RecommendService recommendService;

    @GetMapping("/songs")
    public Result getRecommendSongs(@RequestHeader("token") String token) {
        // 1. 从 token 解析 uid (这里假设你已有 BaseContext 或解析工具)
        Integer uid = JwtUtils.getUserId(token);

        List<Song> songs = recommendService.getSongsForUser(uid);
        return Result.success(songs);
    }

//     供管理员手动触发计算的接口
//    @PostMapping("/refresh")
//    public Result triggerRefresh() {
//        recommendService.refreshAllRecommendations();
//        return Result.success("计算任务已启动");
//    }
}