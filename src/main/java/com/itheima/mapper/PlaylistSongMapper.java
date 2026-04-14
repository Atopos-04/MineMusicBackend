package com.itheima.mapper;

import org.apache.ibatis.annotations.*;

@Mapper
public interface PlaylistSongMapper {

    /**
     * 根据歌单ID删除中间表的所有关联记录
     * 在删除歌单主表记录前，必须先调用此方法清理关联数据
     */
    @Delete("delete from playlist_song where pid = #{pid}")
    int deleteByPid(Integer pid);

    /**
     * 向中间表插入关联记录
     * 使用 IGNORE 可以配合数据库唯一索引防止重复收藏报错
     */
    @Insert("insert ignore into playlist_song(pid, sid, add_time) values(#{pid}, #{sid}, now())")
    int insert(@Param("pid") Integer pid, @Param("sid") Integer sid);

    /**
     * 检查歌曲是否已在歌单中
     */
    @Select("select count(*) from playlist_song where pid = #{pid} and sid = #{sid}")
    int countByPidAndSid(@Param("pid") Integer pid, @Param("sid") Integer sid);

    @Delete("delete from playlist_song where sid = #{sid}")
    int deleteBySid(Integer sid);

    /**
     * 从指定歌单中移除指定歌曲
     * 仅删除中间表的关联关系，不影响 song 表
     */
    @Delete("delete from playlist_song where pid = #{pid} and sid = #{sid}")
    int deleteRelation(@Param("pid") Integer pid, @Param("sid") Integer sid);

    /**
     * 级联删除：删除所有收藏了该歌手歌曲的记录
     * 逻辑：通过 song 表的 aid 过滤出对应的 sid，再从 playlist_song 中删除
     */
    @Delete("DELETE ps FROM playlist_song ps " +
            "JOIN song s ON ps.sid = s.sid " +
            "WHERE s.aid = #{aid}")
    int deleteByArtistId(@Param("aid") Integer aid);
}