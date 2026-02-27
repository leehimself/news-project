package com.news.recommend.service;

import com.news.recommend.pojo.UserBehavior;
import java.util.List;

public interface UserBehaviorService {
    
    void recordBehavior(Long userId, Long newsId, Integer behaviorType, Integer duration);
    
    List<UserBehavior> getUserBehaviors(Long userId);
    
    List<UserBehavior> getUserBehaviorsByType(Long userId, Integer behaviorType);
}
