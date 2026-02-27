package com.news.recommend.service.impl;

import com.news.recommend.mapper.UserBehaviorMapper;
import com.news.recommend.pojo.UserBehavior;
import com.news.recommend.service.UserBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserBehaviorServiceImpl implements UserBehaviorService {

    private static final String USER_BEHAVIOR_KEY = "user:behavior:";
    private static final String USER_PREFERENCES_KEY = "user:preferences:";

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional
    public void recordBehavior(Long userId, Long newsId, Integer behaviorType, Integer duration) {
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(userId);
        behavior.setNewsId(newsId);
        behavior.setBehaviorType(behaviorType);
        behavior.setDuration(duration);
        behavior.setCreateTime(LocalDateTime.now());
        userBehaviorMapper.insert(behavior);

        String key = USER_BEHAVIOR_KEY + userId;
        redisTemplate.opsForList().leftPush(key, behavior);
        redisTemplate.opsForList().trim(key, 0, 99);

        updateUserPreferences(userId, newsId, behaviorType, duration);
    }

    @Override
    public List<UserBehavior> getUserBehaviors(Long userId) {
        return userBehaviorMapper.findByUserId(userId);
    }

    @Override
    public List<UserBehavior> getUserBehaviorsByType(Long userId, Integer behaviorType) {
        return userBehaviorMapper.findByUserIdAndType(userId, behaviorType);
    }

    private void updateUserPreferences(Long userId, Long newsId, Integer behaviorType, Integer duration) {
        String key = USER_PREFERENCES_KEY + userId;
        double score = calculateBehaviorScore(behaviorType, duration);
        redisTemplate.opsForZSet().incrementScore(key, newsId.toString(), score);
    }

    private double calculateBehaviorScore(Integer behaviorType, Integer duration) {
        double baseScore = switch (behaviorType) {
            case 1 -> 1.0;
            case 2 -> 3.0;
            case 3 -> 5.0;
            case 4 -> 4.0;
            case 5 -> 2.0;
            default -> 0.0;
        };
        double durationBonus = duration != null ? Math.min(duration / 60.0, 5.0) : 0;
        return baseScore + durationBonus;
    }
}
