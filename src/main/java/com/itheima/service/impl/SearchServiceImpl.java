package com.itheima.service.impl;

import com.itheima.mapper.SearchMapper;
import com.itheima.pojo.SearchResult;
import com.itheima.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SearchServiceImpl implements SearchService {

    @Autowired
    private SearchMapper searchMapper;

    @Override
    public SearchResult globalSearch(String keyword) {
        SearchResult result = new SearchResult();

        result.setSongs(searchMapper.searchSongs(keyword));
        result.setArtists(searchMapper.searchArtists(keyword));
        result.setAlbums(searchMapper.searchAlbums(keyword));

        return result;
    }
}