package com.itheima.service;

import com.itheima.pojo.Comment;
import com.itheima.pojo.CommentVO;

import java.util.List;

public interface CommentService {
    void addComment(Comment comment);

    List<CommentVO> getCommentList(Integer sid);
}