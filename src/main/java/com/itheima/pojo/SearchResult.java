package com.itheima.pojo;


import lombok.Data;
import java.util.List;

/**
 * 封装综合搜索的结果集
 */
@Data
public class SearchResult {
    private List<Song> songs;     // 匹配的歌曲列表
    private List<Artist> artists; // 匹配的歌手列表
    private List<Album> albums;   // 匹配的专辑列表
}