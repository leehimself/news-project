package com.news.recommend.service;

import com.news.recommend.pojo.News;
import java.util.List;

public interface NewsService {
    
    List<News> findAll();
    
    News findById(Long id);
    
    List<News> findByCategoryId(Long categoryId);
    
    List<News> getHotNews(Integer limit);
    
    List<News> searchByKeyword(String keyword);
    
    List<News> getRecommendNews(Long userId, Integer limit);
    
    void addNews(News news);
    
    void updateNews(News news);
    
    void deleteNews(Long id);
    
    void recordView(Long newsId);
    
    void recordLike(Long newsId);
    
    void recordComment(Long newsId);
    
    void recordCollect(Long newsId);
    
    void recordShare(Long newsId);

    Long count();
}
