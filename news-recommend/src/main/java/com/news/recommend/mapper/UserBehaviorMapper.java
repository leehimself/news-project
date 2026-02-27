package com.news.recommend.mapper;

import com.news.recommend.pojo.UserBehavior;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserBehaviorMapper {
    
    void insert(UserBehavior behavior);
    
    void insertUserBehavior(@Param("userId") Long userId, @Param("newsId") Long newsId, @Param("behaviorType") Integer behaviorType, @Param("duration") Integer duration);
    
    List<UserBehavior> findByUserId(@Param("userId") Long userId);
    
    List<UserBehavior> findByUserIdAndType(@Param("userId") Long userId, @Param("behaviorType") Integer behaviorType);
    
    Long countByNewsIdAndType(@Param("newsId") Long newsId, @Param("behaviorType") Integer behaviorType);
}
