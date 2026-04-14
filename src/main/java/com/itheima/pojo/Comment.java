package com.itheima.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Comment {
    private Integer cid;
    private Integer sid;
    private Integer uid;
    private String content;
    private Integer parentCid; // 父评论ID，用于回复
    private LocalDateTime createTime;
}