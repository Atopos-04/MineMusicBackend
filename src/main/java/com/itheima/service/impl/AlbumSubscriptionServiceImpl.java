package com.itheima.service.impl;

import com.itheima.mapper.AlbumSubscriptionMapper;
import com.itheima.pojo.Album;
import com.itheima.service.AlbumSubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlbumSubscriptionServiceImpl implements AlbumSubscriptionService {
    @Autowired
    private AlbumSubscriptionMapper albumSubscriptionMapper;

    @Override
    public void subscribe(Integer uid, Integer alid) {
        // 防止重复订阅
        if (!isSubscribed(uid, alid)) {
            albumSubscriptionMapper.insert(uid, alid);
        }
    }

    @Override
    public void unsubscribe(Integer uid, Integer alid) {
        albumSubscriptionMapper.delete(uid, alid);
    }

    @Override
    public boolean isSubscribed(Integer uid, Integer alid) {
        return albumSubscriptionMapper.countByUidAndAlid(uid, alid) > 0;
    }

    @Override
    public List<Album> getMyAlbumSubscriptions(Integer uid) {
        return albumSubscriptionMapper.findSubscribedAlbums(uid);
    }
}