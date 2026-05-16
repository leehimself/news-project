package com.news.recommend.mapper;

import com.news.recommend.pojo.Favorite;
import com.news.recommend.pojo.News;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FavoriteMapper {
    
    // 添加收藏
    void insert(Favorite favorite);
    
    // 取消收藏，返回受影响行数
    int deleteByUserIdAndNewsId(@Param("userId") Long userId, @Param("newsId") Long newsId);
    
    // 查询用户是否已收藏
    Favorite findByUserIdAndNewsId(@Param("userId") Long userId, @Param("newsId") Long newsId);
    
    // 查询用户的收藏列表
    List<Favorite> findByUserId(@Param("userId") Long userId);
    
    // 查询用户的收藏列表（带分页）
    List<Favorite> findByUserIdWithNews(@Param("userId") Long userId, @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    // 统计用户收藏数量
    Long countByUserId(@Param("userId") Long userId);
    
    // 统计新闻被收藏数量
    Long countByNewsId(@Param("newsId") Long newsId);
}
