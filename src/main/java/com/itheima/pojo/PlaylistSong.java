package com.itheima.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PlaylistSong {
    private Integer id;
    private Integer pid;
    private Integer sid;
    private LocalDateTime addTime;
}