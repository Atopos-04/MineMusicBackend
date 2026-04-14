package com.itheima.pojo;

import lombok.Data;

@Data
public class Artist {
    private Integer aid;      // 歌手ID
    private String name;      // 歌手姓名
    private String avatar;    // 歌手头像
    private String intro;     // 歌手简介
    private String area;      // 地区
}