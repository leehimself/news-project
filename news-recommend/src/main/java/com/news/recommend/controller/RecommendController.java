package com.news.recommend.controller;

import com.news.recommend.pojo.News;
import com.news.recommend.pojo.Result;
import com.news.recommend.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Autowired
    private RecommendService recommendService;

    @GetMapping("/hot")
    public Result<List<News>> getHotRecommend(@RequestParam(defaultValue = "10") Integer limit) {
        List<News> recommendations = recommendService.getHotRecommend(limit);
        return Result.success(recommendations);
    }

    @GetMapping("/personalized/{userId}")
    public Result<List<News>> getPersonalizedRecommend(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<News> recommendations = recommendService.getPersonalizedRecommend(userId, limit);
        return Result.success(recommendations);
    }

    @GetMapping("/category/{categoryId}")
    public Result<List<News>> getCategoryRecommend(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<News> recommendations = recommendService.getCategoryRecommend(categoryId, limit);
        return Result.success(recommendations);
    }

    @PostMapping("/refresh")
    public Result<String> refreshHotCache() {
        recommendService.refreshHotNewsCache();
        return Result.success("缓存刷新成功");
    }
}
