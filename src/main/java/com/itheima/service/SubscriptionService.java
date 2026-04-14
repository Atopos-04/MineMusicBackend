package com.itheima.service;
import java.util.List;
import java.util.Map;

public interface SubscriptionService {
    void subscribe(Integer uid, Integer aid);
    void unsubscribe(Integer uid, Integer aid);
    boolean isSubscribed(Integer uid, Integer aid);
    List<Map<String, Object>> getMySubscriptions(Integer uid);
}