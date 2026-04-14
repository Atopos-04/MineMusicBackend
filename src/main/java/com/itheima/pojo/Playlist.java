package com.itheima.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Playlist {
    private Integer pid;          // 歌单ID
    private Integer uid;          // 创建者用户ID
    private String name;          // 歌单名称
    private String description;   // 简介
    private String cover;         // 封面
    private Integer type;         // 类型 (0:喜欢, 1:自建)
    private Integer playCount;    // 播放量
    private LocalDateTime createTime;
}