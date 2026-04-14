package com.itheima.service;

import com.itheima.pojo.Album;

import java.util.List;

public interface AlbumSubscriptionService {
    void subscribe(Integer uid, Integer alid);
    void unsubscribe(Integer uid, Integer alid);
    boolean isSubscribed(Integer uid, Integer alid);
    List<Album> getMyAlbumSubscriptions(Integer uid);
}