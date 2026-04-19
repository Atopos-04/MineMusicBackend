package com.itheima.service.impl;

import com.itheima.pojo.Song;
import com.itheima.pojo.UserAlbumSubscription;
import com.itheima.mapper.RecommendMapper;
import com.itheima.service.RecommendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;
import com.itheima.pojo.UserArtistSubscription;
import java.util.*;


@Slf4j
@Service
public class RecommendServiceImpl implements RecommendService {

    @Autowired
    private RecommendMapper recommendMapper;

    @Override
    public List<Song> getSongsForUser(Integer uid) {
        // 从预计算表中获取 14 首高分推荐歌曲
        List<Song> recommendedSongs = recommendMapper.getRecommendSongsDetail(uid, 14);

        if (recommendedSongs == null || recommendedSongs.isEmpty()) {
            log.info("用户 {} 无个性化推荐数据，触发冷启动策略：返回热门歌曲", uid);
            return recommendMapper.getPopularSongs(14);
        }

        return recommendedSongs;
    }

    @Override
    @Transactional
    @Scheduled(cron = "0 * * * * ?")
    public void refreshAllRecommendations() {
        log.info("开始执行 [双维度加权] 推荐算法定时任务...");

        // 1. 基础数据准备
        List<UserAlbumSubscription> allAlbumSubs = recommendMapper.findAllSubscriptions();
        List<UserArtistSubscription> allArtistSubs = recommendMapper.findAllArtistSubscriptions();

        if (allAlbumSubs.isEmpty() && allArtistSubs.isEmpty()) {
            log.warn("全站暂无订阅数据，取消计算");
            return;
        }

        // 2. 构建 用户 -> 兴趣项 的快速映射
        Map<Integer, List<Integer>> userToAlbumsMap = allAlbumSubs.stream()
                .collect(Collectors.groupingBy(UserAlbumSubscription::getUid,
                        Collectors.mapping(UserAlbumSubscription::getAlid, Collectors.toList())));

        Map<Integer, List<Integer>> userToArtistsMap = allArtistSubs.stream()
                .collect(Collectors.groupingBy(UserArtistSubscription::getUid,
                        Collectors.mapping(UserArtistSubscription::getAid, Collectors.toList())));

        // 获取全站活跃用户集合
        Set<Integer> allUids = new HashSet<>();
        allUids.addAll(userToAlbumsMap.keySet());
        allUids.addAll(userToArtistsMap.keySet());

        // 3. 遍历用户，计算推荐分值
        allUids.forEach(uid -> {
            // Key: 歌曲ID, Value: 推荐分值
            Map<Integer, Double> scoreMap = new HashMap<>();

            List<Integer> myAlbumIds = userToAlbumsMap.getOrDefault(uid, new ArrayList<>());
            List<Integer> myArtistIds = userToArtistsMap.getOrDefault(uid, new ArrayList<>());

            // --- 维度一：基于专辑订阅的邻居推荐 (权重 0.7) ---
            for (Integer myAlid : myAlbumIds) {
                List<Integer> neighbors = allAlbumSubs.stream()
                        .filter(s -> s.getAlid().equals(myAlid) && !s.getUid().equals(uid))
                        .map(UserAlbumSubscription::getUid).distinct().collect(Collectors.toList());

                for (Integer neighborUid : neighbors) {
                    List<Integer> neighborAlbums = userToAlbumsMap.getOrDefault(neighborUid, new ArrayList<>());
                    for (Integer nAlid : neighborAlbums) {
                        if (!myAlbumIds.contains(nAlid)) {
                            List<Integer> sids = recommendMapper.findSidsByAlid(nAlid);
                            sids.forEach(sid -> scoreMap.put(sid, scoreMap.getOrDefault(sid, 0.0) + 0.7));
                        }
                    }
                }
            }

            // --- 维度二：基于歌手关注的邻居推荐 (权重 0.3) ---
            for (Integer myAid : myArtistIds) {
                List<Integer> neighbors = allArtistSubs.stream()
                        .filter(s -> s.getAid().equals(myAid) && !s.getUid().equals(uid))
                        .map(UserArtistSubscription::getUid).distinct().collect(Collectors.toList());

                for (Integer neighborUid : neighbors) {
                    List<Integer> neighborArtists = userToArtistsMap.getOrDefault(neighborUid, new ArrayList<>());
                    for (Integer nAid : neighborArtists) {
                        if (!myArtistIds.contains(nAid)) {
                            List<Integer> sids = recommendMapper.findSidsByAid(nAid);
                            sids.forEach(sid -> scoreMap.put(sid, scoreMap.getOrDefault(sid, 0.0) + 0.3));
                        }
                    }
                }
            }

            // 4. 结果持久化
            recommendMapper.deleteByUid(uid);

            // 按照分值从高到低排序，取前 14 条存入数据库
            scoreMap.entrySet().stream()
                    .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                    .limit(14)
                    .forEach(entry -> {
                        recommendMapper.insertRecommend(uid, entry.getKey(), entry.getValue());
                    });
        });

        log.info("全局推荐数据刷新完成，处理用户数：{}", allUids.size());
    }
}