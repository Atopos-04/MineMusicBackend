package com.itheima.controller;

import com.itheima.pojo.Result;
import com.itheima.pojo.SearchResult;
import com.itheima.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @GetMapping("/global")
    public Result search(@RequestParam String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.success(new SearchResult());
        }

        SearchResult searchResult = searchService.globalSearch(keyword);
        return Result.success(searchResult);
    }
}