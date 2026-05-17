package com.news.recommend.controller;

import com.news.recommend.pojo.News;
import com.news.recommend.pojo.Result;
import com.news.recommend.service.NewsService;
import com.news.recommend.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    @Autowired
    private NewsService newsService;

    @Autowired
    private RecommendService recommendService;

    @GetMapping("/list")
    public Result<List<News>> list() {
        List<News> newsList = newsService.findAll();
        return Result.success(newsList);
    }

    @GetMapping("/{id}")
    public Result<News> getById(@PathVariable Long id) {
        News news = newsService.findById(id);
        if (news == null) {
            return Result.error("新闻不存在");
        }
        newsService.recordView(id);
        return Result.success(news);
    }

    @GetMapping("/category/{categoryId}")
    public Result<List<News>> getByCategory(@PathVariable Long categoryId) {
        List<News> newsList = newsService.findByCategoryId(categoryId);
        return Result.success(newsList);
    }

    @GetMapping("/hot")
    public Result<List<News>> getHotNews(@RequestParam(defaultValue = "10") Integer limit) {
        List<News> hotNews = recommendService.getHotRecommend(limit);
        return Result.success(hotNews);
    }

    @GetMapping("/recommend")
    public Result<List<News>> getRecommend(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<News> recommendations = newsService.getRecommendNews(userId, limit);
        return Result.success(recommendations);
    }

    @GetMapping("/recommend/item-based")
    public Result<List<News>> getItemBasedRecommend(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "6") Integer limit) {
        List<News> recommendations = recommendService.getItemBasedRecommend(userId, limit);
        return Result.success(recommendations);
    }

    @GetMapping("/search")
    public Result<List<News>> search(@RequestParam String keyword) {
        List<News> newsList = newsService.searchByKeyword(keyword);
        return Result.success(newsList);
    }

    @PostMapping
    public Result<String> add(@RequestBody News news) {
        newsService.addNews(news);
        return Result.success("添加成功");
    }

    @PutMapping
    public Result<String> update(@RequestBody News news) {
        newsService.updateNews(news);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        newsService.deleteNews(id);
        return Result.success("删除成功");
    }

    @PostMapping("/{id}/like")
    public Result<String> like(@PathVariable Long id) {
        newsService.recordLike(id);
        return Result.success("点赞成功");
    }

    @PostMapping("/{id}/comment")
    public Result<String> comment(@PathVariable Long id) {
        newsService.recordComment(id);
        return Result.success("评论成功");
    }

    @PostMapping("/{id}/collect")
    public Result<String> collect(@PathVariable Long id) {
        newsService.recordCollect(id);
        return Result.success("收藏成功");
    }

    @PostMapping("/{id}/share")
    public Result<String> share(@PathVariable Long id) {
        newsService.recordShare(id);
        return Result.success("分享成功");
    }
}
