package com.itheima.pojo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 歌曲实体类
 */
@Data
public class Song {
    private Integer sid;        // 歌曲ID
    private String title;       // 歌曲标题
    private Integer aid;        // 所属歌手ID (关联 artist 表)
    private Integer alid;       // 所属专辑ID (关联 album 表)
    private String duration;    // 时长
    private String cover;       // 歌曲封面
    private String url;         // 音频文件地址
    private String mvUrl;      // MV视频文件地址 (对应数据库 mv_url 字段)
    private String lyric;       // 歌词内容 (存入的是解析后的歌词文本字符串)
    private Integer playCount;  // 播放量
    private LocalDateTime createTime; // 创建时间

    private String singerName;  // 歌手名(数据库中没有该字段)
    private String albumTitle;  // 专辑名(数据库中没有该字段)
}