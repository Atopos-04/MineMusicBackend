package com.itheima.service.impl;

import com.itheima.mapper.AlbumMapper;
import com.itheima.mapper.ArtistMapper;
import com.itheima.mapper.PlaylistSongMapper;
import com.itheima.mapper.SongMapper;
import com.itheima.pojo.Artist;
import com.itheima.pojo.Result;
import com.itheima.service.ArtistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class ArtistServiceImpl implements ArtistService {

    @Autowired
    private ArtistMapper artistMapper;

    @Override
    public void add(Artist artist) {
        artistMapper.insert(artist);
    }

    @Autowired
    private AlbumMapper albumMapper;
    @Autowired
    private SongMapper songMapper;
    @Autowired
    private PlaylistSongMapper playlistSongMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteArtist(Integer aid) {
        // 1. 检查歌手是否存在
        Artist artist = artistMapper.getById(aid);
        if (artist == null) {
            return Result.error("歌手不存在");
        }

        // 2. 级联清理第一步：删除该歌手所有歌曲在“歌单中间表”里的收藏记录
        // 因为 playlist_song 依赖 song 表，必须最先删除
        playlistSongMapper.deleteByArtistId(aid);

        // 3. 级联清理第二步：删除该歌手的所有歌曲记录
        songMapper.deleteByAid(aid);

        // 4. 级联清理第三步：删除该歌手的所有专辑记录
        albumMapper.deleteByAid(aid);

        // 5. 最后：删除歌手本人
        int rows = artistMapper.deleteById(aid);

        return rows > 0 ? Result.success(null) : Result.error("删除失败");
    }

    @Override
    public List<Map<String, Object>> getAllArtists() {
        return artistMapper.findAllArtists();
    }

    @Override
    public void update(Artist artist) {
        artistMapper.update(artist);
    }

    @Override
    public Artist getById(Integer aid) {
        return artistMapper.findById(aid);
    }
}