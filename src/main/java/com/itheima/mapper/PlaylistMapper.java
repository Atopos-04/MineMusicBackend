package com.itheima.mapper;

import com.itheima.pojo.Playlist;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface PlaylistMapper {

    /**
     * 1. 获取用户所有歌单
     * 对应 Service 中的 findByUid
     */
    @Select("select * from playlist where uid = #{uid} order by type asc, create_time desc")
    List<Playlist> findByUid(Integer uid);

    /**
     * 2. 根据ID获取单个歌单详情
     * 用于删除前的类型校验和权限校验
     */
    @Select("select * from playlist where pid = #{pid}")
    Playlist getByPid(Integer pid);

    /**
     * 3. 插入新歌单
     * 对应 Service 中的 insert
     */
    @Insert("insert into playlist(uid, name, description, cover, type, play_count, create_time) " +
            "values(#{uid}, #{name}, #{description}, #{cover}, #{type}, #{playCount}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "pid") // 自动回填自增ID到pojo对象中
    void insert(Playlist playlist);

    /**
     * 4. 删除歌单
     */
    @Delete("delete from playlist where pid = #{pid} and uid = #{uid}")
    int deleteByPid(@Param("pid") Integer pid, @Param("uid") Integer uid);

    /**
     * 修改歌单基本信息（名称和描述）
     */
    @Update("update playlist set name = #{name}, description = #{description} " +
            "where pid = #{pid} and uid = #{uid}")
    int updateInfo(@Param("pid") Integer pid,
                   @Param("name") String name,
                   @Param("description") String description,
                   @Param("uid") Integer uid);

}