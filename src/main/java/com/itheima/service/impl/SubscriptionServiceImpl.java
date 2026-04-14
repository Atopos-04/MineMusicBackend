package com.itheima.service.impl;

import com.itheima.mapper.SubscriptionMapper;
import com.itheima.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    @Autowired
    private SubscriptionMapper subscriptionMapper;

    @Override
    public void subscribe(Integer uid, Integer aid) {
        // 防止重复订阅引发数据库异常
        if (!isSubscribed(uid, aid)) {
            subscriptionMapper.insert(uid, aid);
        }
    }

    @Override
    public void unsubscribe(Integer uid, Integer aid) {
        subscriptionMapper.delete(uid, aid);
    }

    @Override
    public boolean isSubscribed(Integer uid, Integer aid) {
        return subscriptionMapper.countByUidAndAid(uid, aid) > 0;
    }

    @Override
    public List<Map<String, Object>> getMySubscriptions(Integer uid) {
        return subscriptionMapper.findMySubscriptions(uid);
    }
}