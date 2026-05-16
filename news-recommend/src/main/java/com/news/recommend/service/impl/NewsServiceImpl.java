package com.news.recommend.service.impl;

import com.news.recommend.mapper.NewsMapper;
import com.news.recommend.mapper.UserBehaviorMapper;
import com.news.recommend.pojo.News;
import com.news.recommend.pojo.UserBehavior;
import com.news.recommend.service.NewsService;
import com.news.recommend.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class NewsServiceImpl implements NewsService {

    private static final String NEWS_CACHE_KEY = "news:";
    private static final String HOT_NEWS_KEY = "hot:news";
    private static final long CACHE_EXPIRE_HOURS = 2;

    @Autowired
    private NewsMapper newsMapper;

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RecommendService recommendService;

    @Override
    public List<News> findAll() {
        return newsMapper.findAll();
    }

    @Override
    public News findById(Long id) {
        String cacheKey = NEWS_CACHE_KEY + id;
        News news = (News) redisTemplate.opsForValue().get(cacheKey);
        if (news != null) {
            return news;
        }
        news = newsMapper.findById(id);
        if (news != null) {
            redisTemplate.opsForValue().set(cacheKey, news, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        }
        return news;
    }

    @Override
    public List<News> findByCategoryId(Long categoryId) {
        return newsMapper.findByCategoryId(categoryId);
    }

    @Override
    public List<News> getHotNews(Integer limit) {
        return newsMapper.findHotNews(limit);
    }

    @Override
    public List<News> searchByKeyword(String keyword) {
        return newsMapper.searchByKeyword(keyword);
    }

    @Override
    public List<News> getRecommendNews(Long userId, Integer limit) {
        if (userId == null) {
            return getHotNews(limit);
        }
        return recommendService.getPersonalizedRecommend(userId, limit);
    }

    @Override
    @Transactional
    public void addNews(News news) {
        news.setViewCount(0);
        news.setLikeCount(0);
        news.setCommentCount(0);
        news.setCollectCount(0);
        news.setShareCount(0);
        news.setHotScore(0.0);
        news.setStatus(1);
        news.setCreateTime(LocalDateTime.now());
        news.setUpdateTime(LocalDateTime.now());
        news.setPublishTime(LocalDateTime.now());
        newsMapper.insert(news);
    }

    @Override
    @Transactional
    public void updateNews(News news) {
        news.setUpdateTime(LocalDateTime.now());
        newsMapper.update(news);
        redisTemplate.delete(NEWS_CACHE_KEY + news.getId());
    }

    @Override
    @Transactional
    public void deleteNews(Long id) {
        newsMapper.deleteById(id);
        redisTemplate.delete(NEWS_CACHE_KEY + id);
    }

    @Override
    public void recordView(Long newsId) {
        newsMapper.incrementViewCount(newsId);
        recommendService.updateHotScore(newsId);
        redisTemplate.delete(NEWS_CACHE_KEY + newsId);
    }

    @Override
    public void recordLike(Long newsId) {
        newsMapper.incrementLikeCount(newsId);
        recommendService.updateHotScore(newsId);
        redisTemplate.delete(NEWS_CACHE_KEY + newsId);
    }

    @Override
    public void recordComment(Long newsId) {
        newsMapper.incrementCommentCount(newsId);
        recommendService.updateHotScore(newsId);
        redisTemplate.delete(NEWS_CACHE_KEY + newsId);
    }

    @Override
    public void recordCollect(Long newsId) {
        newsMapper.incrementCollectCount(newsId);
        recommendService.updateHotScore(newsId);
        redisTemplate.delete(NEWS_CACHE_KEY + newsId);
    }

    @Override
    public void recordShare(Long newsId) {
        newsMapper.incrementShareCount(newsId);
        recommendService.updateHotScore(newsId);
    }

    @Override
    public Long count() {
        return newsMapper.count();
    }
}
