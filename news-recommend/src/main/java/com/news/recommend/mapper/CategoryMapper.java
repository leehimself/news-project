package com.news.recommend.mapper;

import com.news.recommend.pojo.Category;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface CategoryMapper {
    
    List<Category> findAll();
    
    Category findById(Long id);
    
    void insert(Category category);
    
    void update(Category category);
    
    void deleteById(Long id);
}
