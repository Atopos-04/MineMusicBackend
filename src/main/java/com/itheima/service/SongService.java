package com.itheima.service;

import com.itheima.pojo.Result;
import com.itheima.pojo.Song;
import com.itheima.pojo.SongDetailDTO;

import java.util.List;

public interface SongService {
    /**
     * 添加歌曲
     * @param song 歌曲对象
     */
    void add(Song song);
    List<Song> getSongsByAlid(Integer alid); // 新增
    Result deleteSong(Integer sid, Integer aid, Integer alid);
    Song getById(Integer sid);
    void updatePlayCount(Integer sid);
    String getCoverUrlBySid(Integer sid);

    List<Song> getLatestSubscribedSongs(Integer uid);

    List<Song> getLatestSongsBySubscribedArtists(Integer uid);

    //    Song getSongDetail(Integer sid);
    SongDetailDTO getSongDetail(Integer sid);

    /**
     * 获取相关MV推荐
     * @param sid 当前播放的歌曲ID
     * @return 推荐歌曲列表
     */
    List<Song> getRelatedMvList(Integer sid);

}