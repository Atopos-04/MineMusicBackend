package com.itheima.mapper;

import com.itheima.pojo.Song;
import com.itheima.pojo.SongDetailDTO;
import org.apache.ibatis.annotations.*;

import java.util.List;


@Mapper
public interface SongMapper {
    /**
     * 根据歌单ID查询该歌单下的所有歌曲详细信息
     * 关联 playlist_song 和 song 表
     */
    @Select("SELECT " +
            "s.*, " +
            "ar.name AS singerName, " +
            "al.title AS albumTitle " +
            "FROM song s " +
            "LEFT JOIN artist ar ON s.aid = ar.aid " +
            "LEFT JOIN album al ON s.alid = al.alid " +
            "JOIN playlist_song ps ON s.sid = ps.sid " +
            "WHERE ps.pid = #{pid} " +
            "ORDER BY ps.add_time DESC") // 建议按添加时间降序
    List<Song> findSongsByPid(Integer pid);

//    @Select("SELECT s.sid, s.title, s.duration, s.play_count as playCount, " +
//            "ar.name as singerName, ar.avatar as avatar, " +
//            "al.title as albumTitle, al.cover as cover " +
//            "FROM song s " +
//            "LEFT JOIN artist ar ON s.aid = ar.aid " +
//            "LEFT JOIN album al ON s.alid = al.alid " +
//            "WHERE s.sid = #{sid}")
//    Song getSongDetailBySid(Integer sid);
@Select("SELECT " +
        "s.title AS songTitle, s.duration, s.cover AS songCover, s.mv_url AS mvUrl, s.play_count AS playCount, " +
        "al.title AS albumTitle, " +
        "ar.name AS artistName, ar.avatar AS artistAvatar " +
        "FROM song s " +
        "LEFT JOIN album al ON s.alid = al.alid " +
        "LEFT JOIN artist ar ON s.aid = ar.aid " +
        "WHERE s.sid = #{sid}")
SongDetailDTO getSongDetailBySid(Integer sid);
    /**
     * 关键方法：确保方法名拼写为 deleteByAlid
     * 参数类型为 Integer
     */
    @Delete("delete from song where alid = #{alid}")
    int deleteByAlid(Integer alid);

    /**
     * 根据专辑ID查询所有歌曲
     */
    @Select("select * from song where alid = #{alid} order by sid asc")
    List<Song> findByAlid(Integer alid);

    /**
     * 统一的插入歌曲方法
     * 无论是通过“歌单管理”还是“专辑管理”添加歌曲，底层调用的都是这个 SQL
     */
    @Insert("insert into song(title, aid, alid, duration, cover, url, mv_url, lyric, play_count, create_time) " +
            "values(#{title}, #{aid}, #{alid}, #{duration}, #{cover}, #{url}, #{mvUrl}, #{lyric}, 0, now())")
    void insert(Song song);

    /**
     * 根据歌曲ID、歌手ID和专辑ID删除歌曲
     * 增加 aid 和 alid 校验是为了防止越权操作或误删
     */
    @Delete("delete from song where sid = #{sid} and aid = #{aid} and alid = #{alid}")
    int deleteBySid(@Param("sid") Integer sid, @Param("aid") Integer aid, @Param("alid") Integer alid);

    /**
     * 根据歌曲ID查询歌曲详情（用于删除前的逻辑检查）
     */
    @Select("select * from song where sid = #{sid}")
    Song getBySid(Integer sid);

    @Delete("delete from song where aid = #{aid}")
    int deleteByAid(Integer aid);

    @Select("SELECT * FROM song WHERE sid = #{sid}")
    Song selectById(Integer sid);

    @Update("UPDATE song SET play_count = play_count + 1 WHERE sid = #{sid}")
    int incrementPlayCount(@Param("sid") Integer sid);

    @Select("select cover from song where sid = #{sid}")
    String findCoverBySid(Integer sid);

    /**
     * 获取用户订阅专辑中的最新10首歌曲
     * @param uid 用户ID
     * @return 歌曲列表
     */
    @Select("SELECT s.*, a.title AS albumTitle, ar.name AS singerName " +
            "FROM song s " +
            "JOIN album a ON s.alid = a.alid " +
            "JOIN artist ar ON s.aid = ar.aid " +
            "WHERE s.alid IN ( " +
            "    SELECT alid FROM user_album_subscription WHERE uid = #{uid} " +
            ") " +
            "ORDER BY s.create_time DESC " +
            "LIMIT 10")
    List<Song> findLatestSubscribedSongs(Integer uid);

    /**
     * 获取用户订阅歌手的最新的10首歌曲
     * @param uid 用户ID
     * @return 歌曲列表
     */
    @Select("SELECT s.*, ar.name AS singerName, a.title AS albumTitle " +
            "FROM song s " +
            "JOIN artist ar ON s.aid = ar.aid " +
            "LEFT JOIN album a ON s.alid = a.alid " +
            "WHERE s.aid IN ( " +
            "    SELECT aid FROM user_artist_subscription WHERE uid = #{uid} " +
            ") " +
            "ORDER BY s.create_time DESC " +
            "LIMIT 10")
    List<Song> findLatestSongsBySubscribedArtists(Integer uid);

    /**
     * 根据当前歌曲sid，推荐其他有MV的歌曲
     * 逻辑：同歌手优先，其余按播放量降序，限制5条
     */
    @Select("SELECT s.sid, s.title, s.cover, s.aid, a.name as singerName " +
            "FROM song s " +
            "LEFT JOIN artist a ON s.aid = a.aid " +
            "WHERE s.mv_url IS NOT NULL AND s.mv_url != '' " +
            "AND s.sid != #{currentSid} " +
            "ORDER BY (CASE WHEN s.aid = #{aid} THEN 0 ELSE 1 END), s.play_count DESC " +
            "LIMIT 5")
    List<Song> getMvRecommendations(@Param("currentSid") Integer currentSid, @Param("aid") Integer aid);

    /**
     * 获取歌曲基本信息（主要为了拿到 aid）
     */
    @Select("SELECT sid, aid FROM song WHERE sid = #{sid}")
    Song getSongBaseInfo(Integer sid);
}