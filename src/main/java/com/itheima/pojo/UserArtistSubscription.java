package com.itheima.pojo;

// UserArtistSubscription.java
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserArtistSubscription {
    private Integer id;
    private Integer uid;
    private Integer aid; // 对应歌手ID
    private LocalDateTime createTime;
}