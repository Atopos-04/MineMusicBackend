package com.itheima.mapper;

import com.itheima.pojo.Song;
import com.itheima.pojo.Artist;
import com.itheima.pojo.Album;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface SearchMapper {

    @Select("SELECT s.*, ar.name AS singerName, al.title AS albumTitle " +
            "FROM song s " +
            "LEFT JOIN artist ar ON s.aid = ar.aid " +
            "LEFT JOIN album al ON s.alid = al.alid " +
            "WHERE s.title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR ar.name LIKE CONCAT('%', #{keyword}, '%') LIMIT 20")
    List<Song> searchSongs(String keyword);

    @Select("SELECT * FROM artist WHERE name LIKE CONCAT('%', #{keyword}, '%') LIMIT 10")
    List<Artist> searchArtists(String keyword);

    @Select("SELECT a.*, ar.name AS singerName " +
            "FROM album a " +
            "LEFT JOIN artist ar ON a.aid = ar.aid " +
            "WHERE a.title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR ar.name LIKE CONCAT('%', #{keyword}, '%') LIMIT 10")
    List<Album> searchAlbums(String keyword);
}