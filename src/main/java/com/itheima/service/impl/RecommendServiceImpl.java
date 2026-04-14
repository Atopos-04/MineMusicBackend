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

@Slf4j
@Service
public class RecommendServiceImpl implements RecommendService {

    @Autowired
    private RecommendMapper recommendMapper;

    /**
     * 查询逻辑：先查推荐缓存表，若无数据则返回热门歌曲（兜底策略）
     */
    @Override
    public List<Song> getSongsForUser(Integer uid) {
        // 尝试从预计算的推荐表中获取 14 首歌曲
        List<Song> recommendedSongs = recommendMapper.getRecommendSongsDetail(uid, 14);

        // 冷启动处理：如果该用户没有推荐数据，返回播放量最高的 14 首歌
        if (recommendedSongs == null || recommendedSongs.isEmpty()) {
            log.info("用户 {} 无推荐数据，触发冷启动策略：返回热门歌曲", uid);
            return recommendMapper.getPopularSongs(14);
        }

        return recommendedSongs;
    }

    /**
     * 核心算法逻辑：Item-CF 简化版
     * 每天凌晨 2 点执行
     */
    @Override
    @Transactional
    @Scheduled(cron = "0 0 2 * * ?")
    public void refreshAllRecommendations() {
        log.info("开始执行推荐算法定时任务...");

        // 1. 获取所有订阅关系数据
        List<UserAlbumSubscription> allSubs = recommendMapper.findAllSubscriptions();
        if (allSubs.isEmpty()) return;

        // 2. 构建 用户 -> 专辑集合 的映射 (User-Items Map)
        Map<Integer, List<Integer>> userToAlbumsMap = allSubs.stream()
                .collect(Collectors.groupingBy(
                        UserAlbumSubscription::getUid,
                        Collectors.mapping(UserAlbumSubscription::getAlid, Collectors.toList())
                ));

        // 3. 遍历每个用户，计算其潜在感兴趣的歌曲
        userToAlbumsMap.forEach((uid, myAlbumIds) -> {
            Set<Integer> recommendedSidSet = new HashSet<>();

            // 算法逻辑：找“邻居”。谁和我收藏了同样的专辑？他们还收藏了什么？
            for (Integer myAlid : myAlbumIds) {
                // 找到也收藏了 myAlid 的其他用户
                List<Integer> neighborUids = allSubs.stream()
                        .filter(s -> s.getAlid().equals(myAlid) && !s.getUid().equals(uid))
                        .map(UserAlbumSubscription::getUid)
                        .distinct()
                        .collect(Collectors.toList());

                for (Integer neighborUid : neighborUids) {
                    // 获取邻居收藏的、但我没收藏的专辑
                    List<Integer> neighborAlbums = userToAlbumsMap.get(neighborUid);
                    for (Integer nAlid : neighborAlbums) {
                        if (!myAlbumIds.contains(nAlid)) {
                            // 提取该相似专辑下的所有歌曲 ID
                            List<Integer> sids = recommendMapper.findSidsByAlid(nAlid);
                            recommendedSidSet.addAll(sids);
                        }
                    }
                }
            }

            // 4. 将计算结果持久化到 recommend_songs 表
            recommendMapper.deleteByUid(uid);

            // 限制每个用户最多存储 20 条推荐结果，并存入数据库
            recommendedSidSet.stream().limit(20).forEach(sid -> {
                recommendMapper.insertRecommend(uid, sid, 1.0); // 基础分设为 1.0
            });
        });

        log.info("全局推荐数据刷新完成，处理用户数：{}", userToAlbumsMap.size());
    }
}