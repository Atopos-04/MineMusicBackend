package com.itheima.mapper;

import com.itheima.pojo.Album;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AlbumMapper {

    @Insert("insert into album(title, aid, cover, pub_date, intro, create_time) " +
            "values(#{title}, #{aid}, #{cover}, #{pubDate}, #{intro}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "alid") // 让 MyBatis 自动把生成的主键填回 album 对象
    void insert(Album album);

    /**
     * 根据歌手ID查询所有专辑，按发行日期降序
     */
    @Select("select * from album where aid = #{aid} order by pub_date desc")
    List<Album> findByAid(Integer aid);

    /**
     * 根据专辑ID和歌手ID删除专辑
     */
    @Delete("delete from album where alid = #{alid} and aid = #{aid}")
    int deleteByAlid(@Param("alid") Integer alid, @Param("aid") Integer aid);

    /**
     * 根据专辑ID查询专辑，用于删除前的判断
     */
    @Select("select * from album where alid = #{alid}")
    Album getByAlid(Integer alid);

    @Delete("delete from album where aid = #{aid}")
    int deleteByAid(Integer aid);

    /**
     * 更新专辑封面 URL
     * @param cover 封面的 OSS 地址
     * @param alid  专辑 ID
     */
    @Update("update album set cover = #{cover} where alid = #{alid}")
    void updateCover(String cover, Integer alid);

    /**
     * 根据专辑ID查询详情
     */
    @Select("select a.alid, a.title, a.aid, a.cover, a.pub_date as pubDate, " +
            "a.intro, a.create_time as createTime, ar.name as singerName " +
            "from album a " +
            "left join artist ar on a.aid = ar.aid " +
            "where a.alid = #{alid}")
    Album findById(Integer alid);

    @Select("SELECT a.*, s.name as singerName " +
            "FROM album a " +
            "LEFT JOIN artist s ON a.aid = s.aid " +
            "ORDER BY a.pub_date DESC " + // 这里将 pubDate 改为 pub_date
            "LIMIT 4")
    List<Album> getLatestAlbums();
}