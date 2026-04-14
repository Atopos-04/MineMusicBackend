package com.itheima.service;

import com.itheima.pojo.Artist;
import com.itheima.pojo.Result;

import java.util.List;
import java.util.Map;

public interface ArtistService {
    void add(Artist artist);

    Result deleteArtist(Integer aid);

    List<Map<String, Object>> getAllArtists();

    void update(Artist artist);
    Artist getById(Integer aid);
}