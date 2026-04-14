package com.itheima.mapper;

import com.itheima.pojo.Comment;
import com.itheima.pojo.CommentVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper {

    @Insert("INSERT INTO comment (sid, uid, content, parent_cid, create_time) " +
            "VALUES (#{sid}, #{uid}, #{content}, #{parentCid}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "cid")
    void insert(Comment comment);

    @Select("SELECT c.*, u.nickname, u.avatar " +
            "FROM comment c " +
            "LEFT JOIN user u ON c.uid = u.uid " +
            "WHERE c.sid = #{sid} " +
            "ORDER BY c.create_time DESC")
    List<CommentVO> getCommentsBySid(Integer sid);


}