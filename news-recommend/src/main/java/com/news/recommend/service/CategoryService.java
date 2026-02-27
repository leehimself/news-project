package com.news.recommend.service;

import com.news.recommend.pojo.Category;
import java.util.List;

public interface CategoryService {
    
    List<Category> findAll();
    
    Category findById(Long id);
    
    void addCategory(Category category);
    
    void updateCategory(Category category);
    
    void deleteCategory(Long id);
}
