package com.news.recommend.service;

import com.news.recommend.pojo.News;
import java.util.List;

public interface RecommendService {
    
    List<News> getHotRecommend(Integer limit);
    
    List<News> getPersonalizedRecommend(Long userId, Integer limit);
    
    List<News> getCategoryRecommend(Long categoryId, Integer limit);
    
    List<News> getItemBasedRecommend(Long userId, Integer limit);
    
    void updateHotScore(Long newsId);
    
    void refreshHotNewsCache();
}
