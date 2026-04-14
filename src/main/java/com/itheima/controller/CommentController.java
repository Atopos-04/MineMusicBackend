package com.itheima.controller;

import com.itheima.pojo.Comment;
import com.itheima.pojo.CommentVO;
import com.itheima.pojo.Result;
import com.itheima.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 发表评论
     * @param comment 评论内容 (sid, content, parentCid)
     * @param uid 拦截器存入的当前登录用户ID
     */
    @PostMapping("/add")
    public Result addComment(@RequestBody Comment comment,
                             @RequestAttribute("uid") Integer uid) {
        // 1. 数据校验
        if (comment.getSid() == null || !StringUtils.hasLength(comment.getContent())) {
            return Result.error("参数不完整");
        }

        // 2. 设置用户ID（来自 Token 解析，不可由前端篡改）
        comment.setUid(uid);

        // 3. 执行发表操作
        try {
            commentService.addComment(comment);
            return Result.success("发表成功");
        } catch (Exception e) {
            return Result.error("发表评论失败");
        }
    }

    /**
     * 根据歌曲 ID 获取所有评论
     * @param sid 歌曲ID
     * @return 评论列表（包含用户信息）
     */
    @GetMapping("/list")
    public Result getList(@RequestParam Integer sid) {
        // 参数校验
        if (sid == null) {
            return Result.error("歌曲ID不能为空");
        }

        // 调用 service 获取列表
        List<CommentVO> list = commentService.getCommentList(sid);

        return Result.success(list);
    }
}