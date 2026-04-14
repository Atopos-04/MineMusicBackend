package com.itheima.service;

import com.itheima.pojo.Playlist;
import com.itheima.pojo.Result;
import com.itheima.pojo.Song;

import java.util.List;

public interface PlaylistService {
    List<Playlist> findAllByUid(Integer uid);

    void add(Playlist playlist);

    Result deletePlaylist(Integer pid, Integer uid);

    Result updateInfo(Integer pid, String name, String description, Integer uid);

    List<Song> getSongsInPlaylist(Integer pid);

    Result addSongToPlaylist(Integer pid, Integer sid);

    Result removeSongFromPlaylist(Integer pid, Integer sid);
}