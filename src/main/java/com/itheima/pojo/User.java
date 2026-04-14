package com.itheima.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data // 使用Lombok自动生成Getter/Setter/ToString
public class User {
    private Integer uid;           // 用户ID
    private String username;      // 账号
    private String password;      // 密码
    private String nickname;      // 昵称
    private String avatar;        // 头像
    private Integer role; // 0: 普通用户, 1: 管理员
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}