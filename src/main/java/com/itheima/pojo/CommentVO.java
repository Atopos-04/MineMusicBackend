package com.itheima.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentVO {
    // 评论表字段
    private Integer cid;
    private Integer sid;
    private Integer uid;
    private String content;
    private Integer parentCid;
    private LocalDateTime createTime;

    // 关联的用户信息
    private String nickname;
    private String avatar;
}