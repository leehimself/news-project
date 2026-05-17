package com.news.recommend.controller;

import com.news.recommend.pojo.Result;
import com.news.recommend.pojo.RssFeed;
import com.news.recommend.mapper.RssFeedMapper;
import com.news.recommend.service.RssFetchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/rss")
public class RssController {

    @Autowired
    private RssFeedMapper rssFeedMapper;

    @Autowired
    private RssFetchService rssFetchService;

    @GetMapping("/feeds")
    public Result<List<RssFeed>> listFeeds() {
        return Result.success(rssFeedMapper.findAll());
    }

    @PostMapping("/feeds")
    public Result<String> addFeed(@RequestBody RssFeed feed) {
        rssFeedMapper.insert(feed);
        return Result.success("添加成功");
    }

    @PutMapping("/feeds/{id}")
    public Result<String> updateFeed(@PathVariable Long id, @RequestBody RssFeed feed) {
        feed.setId(id);
        rssFeedMapper.update(feed);
        return Result.success("更新成功");
    }

    @DeleteMapping("/feeds/{id}")
    public Result<String> deleteFeed(@PathVariable Long id) {
        rssFeedMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @PostMapping("/fetch-all")
    public Result<Map<String, Object>> fetchAll() {
        return Result.success(rssFetchService.fetchAllActiveFeeds());
    }

    @PostMapping("/feeds/{id}/fetch")
    public Result<Map<String, Object>> fetchOne(@PathVariable Long id) {
        return Result.success(rssFetchService.fetchFeedById(id));
    }

    @PostMapping("/recategorize")
    public Result<String> recategorize() {
        int updated = rssFetchService.recategorizeAllNews();
        return Result.success("重新分类完成，更新了 " + updated + " 条新闻");
    }
}
