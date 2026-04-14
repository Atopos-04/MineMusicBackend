package com.itheima.pojo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Album {
    private Integer alid;       // 专辑ID
    private String title;       // 专辑名称
    private Integer aid;        // 所属歌手ID
    private String cover;       // 专辑封面
    private LocalDate pubDate;  // 发行日期 (对应 SQL 的 DATE)
    private String intro;       // 专辑介绍
    private LocalDateTime createTime;

    private String singerName;
}