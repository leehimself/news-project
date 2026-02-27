package com.news.recommend.controller;

import com.news.recommend.pojo.Favorite;
import com.news.recommend.pojo.PageBean;
import com.news.recommend.pojo.Result;
import com.news.recommend.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @PostMapping
    public Result<String> addFavorite(@RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.valueOf(params.get("userId").toString());
            Long newsId = Long.valueOf(params.get("newsId").toString());
            
            favoriteService.addFavorite(userId, newsId);
            return Result.success("收藏成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping
    public Result<String> removeFavorite(@RequestParam Long userId, @RequestParam Long newsId) {
        try {
            favoriteService.removeFavorite(userId, newsId);
            return Result.success("取消收藏成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/check")
    public Result<Map<String, Object>> checkFavorite(@RequestParam Long userId, @RequestParam Long newsId) {
        try {
            boolean isFavorite = favoriteService.isFavorite(userId, newsId);
            Map<String, Object> data = new HashMap<>();
            data.put("isFavorite", isFavorite);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public Result<PageBean<Favorite>> getUserFavorites(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            PageBean<Favorite> pageBean = favoriteService.getUserFavorites(userId, page, pageSize);
            return Result.success(pageBean);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/count/{userId}")
    public Result<Map<String, Object>> getFavoriteCount(@PathVariable Long userId) {
        try {
            Long count = favoriteService.getFavoriteCount(userId);
            Map<String, Object> data = new HashMap<>();
            data.put("count", count);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
