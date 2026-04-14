package com.itheima.mapper;

import com.itheima.pojo.UserArtistSubscription;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface SubscriptionMapper {

    // 1. 关注：插入记录
    @Insert("insert into user_artist_subscription(uid, aid, create_time) " +
            "values(#{uid}, #{aid}, now())")
    void insert(Integer uid, Integer aid);

    // 2. 取消关注：根据 uid 和 aid 删除记录
    @Delete("delete from user_artist_subscription where uid = #{uid} and aid = #{aid}")
    void delete(Integer uid, Integer aid);

    // 3. 检查是否已关注：查询匹配的记录数量
    @Select("select count(*) from user_artist_subscription where uid = #{uid} and aid = #{aid}")
    int countByUidAndAid(Integer uid, Integer aid);

    // 4. 获取关注列表：关联 artist 表查询歌手的 name 和 avatar
    @Select("select a.aid, a.name, a.avatar, s.create_time " +
            "from user_artist_subscription s " +
            "join artist a on s.aid = a.aid " +
            "where s.uid = #{uid} order by s.create_time desc")
    List<Map<String, Object>> findMySubscriptions(Integer uid);
}