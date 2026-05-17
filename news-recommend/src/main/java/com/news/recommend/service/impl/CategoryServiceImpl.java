package com.news.recommend.service.impl;

import com.news.recommend.mapper.CategoryMapper;
import com.news.recommend.pojo.Category;
import com.news.recommend.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class CategoryServiceImpl implements CategoryService {

    private static final String CATEGORY_CACHE_KEY = "categories";
    private static final long CACHE_EXPIRE_HOURS = 24;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @PostConstruct
    public void init() {
        redisTemplate.delete(CATEGORY_CACHE_KEY);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Category> findAll() {
        List<Category> categories = (List<Category>) redisTemplate.opsForValue().get(CATEGORY_CACHE_KEY);
        if (categories != null) {
            return categories;
        }
        categories = categoryMapper.findAll();
        redisTemplate.opsForValue().set(CATEGORY_CACHE_KEY, categories, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        return categories;
    }

    @Override
    public Category findById(Long id) {
        return categoryMapper.findById(id);
    }

    @Override
    @Transactional
    public void addCategory(Category category) {
        category.setStatus(1);
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        categoryMapper.insert(category);
        redisTemplate.delete(CATEGORY_CACHE_KEY);
    }

    @Override
    @Transactional
    public void updateCategory(Category category) {
        category.setUpdateTime(LocalDateTime.now());
        categoryMapper.update(category);
        redisTemplate.delete(CATEGORY_CACHE_KEY);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        categoryMapper.deleteById(id);
        redisTemplate.delete(CATEGORY_CACHE_KEY);
    }
}
