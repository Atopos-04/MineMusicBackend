package com.itheima.pojo;

import lombok.Data;

@Data
public class SongDetailDTO {
    // 歌曲信息
    private String songTitle;
    private String duration;
    private String songCover;
    private String mvUrl;
    private Integer playCount;

    // 专辑信息
    private String albumTitle;

    // 歌手信息
    private String artistName;
    private String artistAvatar;
}