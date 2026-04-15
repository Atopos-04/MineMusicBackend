package com.itheima.service.impl;

import com.itheima.mapper.PlaylistSongMapper;
import com.itheima.mapper.SongMapper;
import com.itheima.pojo.Result;
import com.itheima.pojo.Song;
import com.itheima.pojo.SongDetailDTO;
import com.itheima.service.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SongServiceImpl implements SongService {

    @Autowired
    private SongMapper songMapper;

    @Override
    public void add(Song song) {
        // 这里可以进行一些业务校验，例如判断歌手是否存在等
        songMapper.insert(song);
    }

    @Override
    public List<Song> getSongsByAlid(Integer alid) {
        return songMapper.findByAlid(alid);
    }

    @Autowired
    private PlaylistSongMapper playlistSongMapper; // 需要注入之前写的中间表 Mapper

    @Override
    @Transactional(rollbackFor = Exception.class) // 开启事务
    public Result deleteSong(Integer sid, Integer aid, Integer alid) {
        // 1. 检查歌曲是否存在及其归属
        Song song = songMapper.getBySid(sid);
        if (song == null) {
            return Result.error("歌曲不存在");
        }
        if (!song.getAid().equals(aid) || !song.getAlid().equals(alid)) {
            return Result.error("非法操作：歌曲不属于该歌手或专辑");
        }

        // 2. 先删除所有歌单中对这首歌的收藏记录 (中间表)
        // 需要在 PlaylistSongMapper 中补充 deleteBySid 方法
        playlistSongMapper.deleteBySid(sid);

        // 3. 再删除歌曲主表记录
        int rows = songMapper.deleteBySid(sid, aid, alid);

        return rows > 0 ? Result.success(null) : Result.error("删除失败");
    }

    @Override
    public Song getById(Integer sid) {
        return songMapper.selectById(sid);
    }

    @Override
    public void updatePlayCount(Integer sid) {
        songMapper.incrementPlayCount(sid);
    }

    @Override
    public String getCoverUrlBySid(Integer sid) {
        return songMapper.findCoverBySid(sid);
    }

    @Override
    public List<Song> getLatestSubscribedSongs(Integer uid) {
        return songMapper.findLatestSubscribedSongs(uid);
    }

    @Override
    public List<Song> getLatestSongsBySubscribedArtists(Integer uid) {
        return songMapper.findLatestSongsBySubscribedArtists(uid);
    }

//    @Override
//    public Song getSongDetail(Integer sid) {
//        return songMapper.getSongDetailBySid(sid);
//    }

    @Override
    public SongDetailDTO getSongDetail(Integer sid) {
        return songMapper.getSongDetailBySid(sid);
    }

    @Override
    public List<Song> getRelatedMvList(Integer sid) {
        // 1. 先查询当前歌曲信息，获取其歌手 ID (aid)
        Song currentSong = songMapper.getSongBaseInfo(sid);

        if (currentSong == null) {
            return new ArrayList<>();
        }

        // 2. 执行推荐查询
        return songMapper.getMvRecommendations(sid, currentSong.getAid());
    }
}