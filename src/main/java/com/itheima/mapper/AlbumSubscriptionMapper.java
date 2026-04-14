package com.itheima.mapper;

import com.itheima.pojo.Album;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AlbumSubscriptionMapper {

    // 订阅专辑
    @Insert("insert into user_album_subscription(uid, alid, create_time) " +
            "values(#{uid}, #{alid}, now())")
    void insert(Integer uid, Integer alid);

    // 取消订阅
    @Delete("delete from user_album_subscription where uid = #{uid} and alid = #{alid}")
    void delete(Integer uid, Integer alid);

    // 检查订阅状态
    @Select("select count(*) from user_album_subscription where uid = #{uid} and alid = #{alid}")
    int countByUidAndAlid(Integer uid, Integer alid);

    // 获取订阅的专辑列表（关联查询专辑详情）
    @Select("select a.*, ar.name as singerName from album a " +
            "join user_album_subscription uas on a.alid = uas.alid " +
            "left join artist ar on a.aid = ar.aid " +
            "where uas.uid = #{uid} order by uas.create_time desc")
    List<Album> findSubscribedAlbums(Integer uid);
}