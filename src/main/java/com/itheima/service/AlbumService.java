package com.itheima.service;

import com.itheima.pojo.Album;
import com.itheima.pojo.Result;

import java.util.List;

public interface AlbumService {
    void add(Album album);
    List<Album> findByAid(Integer aid); // 新增方法
    Result deleteAlbum(Integer alid, Integer aid);
    Album getById(Integer alid);
    List<Album> getRecommendAlbums();
}