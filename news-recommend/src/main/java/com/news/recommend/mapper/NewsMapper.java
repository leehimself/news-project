package com.news.recommend.mapper;

import com.news.recommend.pojo.News;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface NewsMapper {
    
    List<News> findAll();
    
    News findById(@Param("id") Long id);
    
    List<News> findByCategoryId(@Param("categoryId") Long categoryId);
    
    List<News> findHotNews(@Param("limit") Integer limit);
    
    List<News> searchByKeyword(@Param("keyword") String keyword);
    
    List<News> findByIds(@Param("ids") List<Long> ids);
    
    void insert(News news);
    
    void update(News news);
    
    void updateHotScore(@Param("id") Long id, @Param("hotScore") Double hotScore);
    
    void incrementViewCount(@Param("id") Long id);
    
    void incrementLikeCount(@Param("id") Long id);
    
    void incrementCommentCount(@Param("id") Long id);
    
    void updateCommentCountDelta(@Param("id") Long id, @Param("delta") Integer delta);

    void updateCommentCount(@Param("id") Long id, @Param("count") Integer count);
    
    void incrementCollectCount(@Param("id") Long id);
    
    void updateCollectCount(@Param("id") Long id, @Param("delta") Integer delta);
    
    void updateShareCount(@Param("id") Long id, @Param("count") Integer count);
    
    void incrementShareCount(@Param("id") Long id);
    
    void deleteById(@Param("id") Long id);

    void updateCategory(@Param("id") Long id, @Param("categoryId") Long categoryId);
    
    Long count();
}
