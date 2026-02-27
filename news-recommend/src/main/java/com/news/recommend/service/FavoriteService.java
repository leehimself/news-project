package com.news.recommend.service;

import com.news.recommend.pojo.Favorite;
import com.news.recommend.pojo.News;
import com.news.recommend.pojo.PageBean;

public interface FavoriteService {
    
    // 添加收藏
    void addFavorite(Long userId, Long newsId);
    
    // 取消收藏
    void removeFavorite(Long userId, Long newsId);
    
    // 查询用户是否已收藏
    boolean isFavorite(Long userId, Long newsId);
    
    // 查询用户的收藏列表（分页）
    PageBean<Favorite> getUserFavorites(Long userId, Integer page, Integer pageSize);
    
    // 统计用户收藏数量
    Long getFavoriteCount(Long userId);
}
