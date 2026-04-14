package com.itheima.mapper;

import com.itheima.pojo.Artist;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ArtistMapper {

    @Insert("insert into artist(name, avatar, intro, area) " +
            "values(#{name}, #{avatar}, #{intro}, #{area})")
    @Options(useGeneratedKeys = true, keyProperty = "aid")
    void insert(Artist artist);

    @Delete("delete from artist where aid = #{aid}")
    int deleteById(Integer aid);

    @Select("select * from artist where aid = #{aid}")
    Artist getById(Integer aid);

    /**
     * 更新歌手头像地址
     * @param cover 数据库中歌手头像字段通常叫 cover 或 pic
     * @param aid   歌手ID
     */
    @Update("update artist set cover = #{cover} where aid = #{aid}")
    void updateCover(@Param("cover") String cover, @Param("aid") Integer aid);

    /**
     * 查询所有歌手列表
     * 按照歌手名称或ID排序
     */
    @Select("SELECT * FROM artist ORDER BY aid ASC")
    List<Map<String, Object>> findAllArtists();

    /**
     * 更新歌手头像 URL
     * @param avatar 头像的 OSS 地址
     * @param aid    歌手 ID
     */
    @Update("update artist set avatar = #{avatar} where aid = #{aid}")
    void updateAvatar(String avatar, Integer aid);

    @Update("<script>" +
            "update artist " +
            "<set>" +
            "  <if test='name != null'>name = #{name},</if>" +
            "  <if test='avatar != null'>avatar = #{avatar},</if>" +
            "  <if test='intro != null'>intro = #{intro},</if>" +
            "  <if test='area != null'>area = #{area},</if>" +
            "</set>" +
            "where aid = #{aid}" +
            "</script>")
    void update(Artist artist);

    @Select("select * from artist where aid = #{aid}")
    Artist findById(Integer aid);
}