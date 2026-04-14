package com.itheima.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserAlbumSubscription {
    private Integer id;
    private Integer uid;
    private Integer alid; // 对应专辑ID (alid)
    private LocalDateTime createTime;
}