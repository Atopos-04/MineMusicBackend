package com.itheima.mapper;

import com.itheima.pojo.Song;
import com.itheima.pojo.UserAlbumSubscription;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RecommendMapper {
    // 1. 获取所有用户的专辑订阅数据
    @Select("SELECT uid, alid FROM user_album_subscription")
    List<UserAlbumSubscription> findAllSubscriptions();

    // 2. 根据专辑ID获取该专辑下所有歌曲
    @Select("SELECT sid FROM song WHERE alid = #{alid}")
    List<Integer> findSidsByAlid(Integer alid);

    // 3. 清空并保存新的推荐结果
    @Delete("DELETE FROM recommend_songs WHERE uid = #{uid}")
    void deleteByUid(Integer uid);

    @Insert("INSERT INTO recommend_songs(uid, sid, score) VALUES(#{uid}, #{sid}, #{score})")
    void insertRecommend(@Param("uid") Integer uid, @Param("sid") Integer sid, @Param("score") Double score);

    // 4. 前端查询：获取推荐歌曲详情
    @Select("SELECT s.*, a.title as albumTitle, ar.name as singerName " +
            "FROM recommend_songs rs " +
            "JOIN song s ON rs.sid = s.sid " +
            "JOIN album a ON s.alid = a.alid " +
            "LEFT JOIN artist ar ON s.aid = ar.aid " +
            "WHERE rs.uid = #{uid} " +
            "ORDER BY rs.score DESC LIMIT #{limit}")
    List<Song> getRecommendSongsDetail(@Param("uid") Integer uid, @Param("limit") Integer limit);

    @Select("SELECT s.*, a.title as albumTitle, ar.name as singerName " +
            "FROM song s " +
            "JOIN album a ON s.alid = a.alid " +
            "LEFT JOIN artist ar ON s.aid = ar.aid " +
            "ORDER BY s.play_count DESC LIMIT #{limit}")
    List<Song> getPopularSongs(Integer limit);
}