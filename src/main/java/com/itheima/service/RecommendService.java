package com.itheima.service;

import com.itheima.pojo.Song;
import java.util.List;

public interface RecommendService {

    /**
     * 为指定用户获取推荐歌曲列表
     * @param uid 用户ID
     * @return 歌曲对象列表
     */
    List<Song> getSongsForUser(Integer uid);

    /**
     * 全局重新计算所有用户的推荐数据（离线任务）
     */
    void refreshAllRecommendations();
}