package com.itheima.service.impl;

import com.itheima.mapper.CommentMapper;
import com.itheima.pojo.Comment;
import com.itheima.pojo.CommentVO;
import com.itheima.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public void addComment(Comment comment) {
        commentMapper.insert(comment);
    }

    @Override
    public List<CommentVO> getCommentList(Integer sid) {
        return commentMapper.getCommentsBySid(sid);
    }
}