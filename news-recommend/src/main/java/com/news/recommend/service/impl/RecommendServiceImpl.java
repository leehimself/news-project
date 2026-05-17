package com.news.recommend.service.impl;

import com.news.recommend.mapper.NewsMapper;
import com.news.recommend.mapper.UserBehaviorMapper;
import com.news.recommend.pojo.News;
import com.news.recommend.pojo.UserBehavior;
import com.news.recommend.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class RecommendServiceImpl implements RecommendService {

    private static final String HOT_NEWS_KEY = "hot:news:list";
    private static final String USER_PREFERENCES_KEY = "user:preferences:";
    private static final String NEWS_CATEGORY_KEY = "news:category:";
    private static final long HOT_CACHE_EXPIRE_MINUTES = 30;

    private static final double VIEW_WEIGHT = 1.0;
    private static final double LIKE_WEIGHT = 3.0;
    private static final double COMMENT_WEIGHT = 5.0;
    private static final double COLLECT_WEIGHT = 4.0;
    private static final double SHARE_WEIGHT = 2.0;
    private static final double TIME_DECAY_FACTOR = 0.1;

    @Autowired
    private NewsMapper newsMapper;

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @PostConstruct
    public void init() {
        refreshHotNewsCache();
    }

    @Override
    public List<News> getHotRecommend(Integer limit) {
        Set<Object> cachedIds = redisTemplate.opsForZSet().reverseRange(HOT_NEWS_KEY, 0, limit - 1);
        if (cachedIds != null && !cachedIds.isEmpty()) {
            List<Long> ids = cachedIds.stream()
                    .map(obj -> Long.parseLong(obj.toString()))
                    .collect(Collectors.toList());
            List<News> newsList = newsMapper.findByIds(ids);
            Map<Long, News> newsMap = newsList.stream()
                    .collect(Collectors.toMap(News::getId, n -> n));
            return ids.stream()
                    .map(newsMap::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        List<News> hotNews = newsMapper.findHotNews(limit);
        refreshHotNewsCache();
        return hotNews;
    }

    @Override
    public List<News> getPersonalizedRecommend(Long userId, Integer limit) {
        String key = USER_PREFERENCES_KEY + userId;
        Set<Object> preferredNewsIds = redisTemplate.opsForZSet().reverseRange(key, 0, limit - 1);
        
        if (preferredNewsIds != null && !preferredNewsIds.isEmpty()) {
            List<Long> ids = preferredNewsIds.stream()
                    .map(obj -> Long.parseLong(obj.toString()))
                    .collect(Collectors.toList());
            List<News> newsList = newsMapper.findByIds(ids);
            if (newsList.size() >= limit) {
                return newsList.subList(0, limit);
            }
        }

        List<UserBehavior> behaviors = userBehaviorMapper.findByUserId(userId);
        if (behaviors.isEmpty()) {
            return getHotRecommend(limit);
        }

        List<Long> behaviorNewsIds = behaviors.stream()
                .map(UserBehavior::getNewsId)
                .distinct()
                .collect(Collectors.toList());
        List<News> behaviorNews = newsMapper.findByIds(behaviorNewsIds);
        Map<Long, News> newsMap = behaviorNews.stream()
                .collect(Collectors.toMap(News::getId, n -> n));

        Map<Long, Integer> categoryPreferences = new HashMap<>();
        for (UserBehavior behavior : behaviors) {
            News news = newsMap.get(behavior.getNewsId());
            if (news != null && news.getCategoryId() != null) {
                int weight = getBehaviorWeight(behavior.getBehaviorType());
                categoryPreferences.merge(news.getCategoryId(), weight, Integer::sum);
            }
        }

        List<Map.Entry<Long, Integer>> sortedCategories = categoryPreferences.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .collect(Collectors.toList());

        List<News> recommendations = new ArrayList<>();
        Set<Long> addedIds = new HashSet<>();
        
        for (Map.Entry<Long, Integer> entry : sortedCategories) {
            if (recommendations.size() >= limit) break;
            List<News> categoryNews = newsMapper.findByCategoryId(entry.getKey());
            for (News news : categoryNews) {
                if (!addedIds.contains(news.getId())) {
                    recommendations.add(news);
                    addedIds.add(news.getId());
                    if (recommendations.size() >= limit) break;
                }
            }
        }

        if (recommendations.size() < limit) {
            List<News> hotNews = getHotRecommend(limit - recommendations.size());
            for (News news : hotNews) {
                if (!addedIds.contains(news.getId())) {
                    recommendations.add(news);
                    addedIds.add(news.getId());
                }
            }
        }

        return recommendations;
    }

    @Override
    public List<News> getCategoryRecommend(Long categoryId, Integer limit) {
        String key = NEWS_CATEGORY_KEY + categoryId;
        Set<Object> cachedIds = redisTemplate.opsForZSet().reverseRange(key, 0, limit - 1);
        
        if (cachedIds != null && !cachedIds.isEmpty()) {
            List<Long> ids = cachedIds.stream()
                    .map(obj -> Long.parseLong(obj.toString()))
                    .collect(Collectors.toList());
            return newsMapper.findByIds(ids);
        }
        
        return newsMapper.findByCategoryId(categoryId);
    }

    @Override
    public void updateHotScore(Long newsId) {
        News news = newsMapper.findById(newsId);
        if (news == null) return;

        double hotScore = calculateHotScore(news);
        newsMapper.updateHotScore(newsId, hotScore);
        
        redisTemplate.opsForZSet().add(HOT_NEWS_KEY, newsId.toString(), hotScore);
        
        if (news.getCategoryId() != null) {
            String categoryKey = NEWS_CATEGORY_KEY + news.getCategoryId();
            redisTemplate.opsForZSet().add(categoryKey, newsId.toString(), hotScore);
        }
    }

    @Override
    public void refreshHotNewsCache() {
        List<News> hotNews = newsMapper.findHotNews(500);
        redisTemplate.delete(HOT_NEWS_KEY);
        for (News news : hotNews) {
            double hotScore = calculateHotScore(news);
            newsMapper.updateHotScore(news.getId(), hotScore);
            redisTemplate.opsForZSet().add(HOT_NEWS_KEY, news.getId().toString(), hotScore);

            if (news.getCategoryId() != null) {
                String categoryKey = NEWS_CATEGORY_KEY + news.getCategoryId();
                redisTemplate.opsForZSet().add(categoryKey, news.getId().toString(), hotScore);
            }
        }
        redisTemplate.expire(HOT_NEWS_KEY, HOT_CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
    }

    private double calculateHotScore(News news) {
        double viewCount = news.getViewCount() != null ? news.getViewCount() : 0;
        double likeCount = news.getLikeCount() != null ? news.getLikeCount() : 0;
        double commentCount = news.getCommentCount() != null ? news.getCommentCount() : 0;
        double collectCount = news.getCollectCount() != null ? news.getCollectCount() : 0;
        double shareCount = news.getShareCount() != null ? news.getShareCount() : 0;

        double baseScore = viewCount * VIEW_WEIGHT
                + likeCount * LIKE_WEIGHT
                + commentCount * COMMENT_WEIGHT
                + collectCount * COLLECT_WEIGHT
                + shareCount * SHARE_WEIGHT;

        if (news.getPublishTime() == null) {
            return baseScore;
        }

        long hoursSincePublish = java.time.Duration.between(
                news.getPublishTime(),
                java.time.LocalDateTime.now()
        ).toHours();

        double timeDecay = Math.exp(-TIME_DECAY_FACTOR * hoursSincePublish / 24.0);

        return baseScore * timeDecay;
    }

    private int getBehaviorWeight(Integer behaviorType) {
        return switch (behaviorType) {
            case 1 -> 1;
            case 2 -> 3;
            case 3 -> 5;
            case 4 -> 4;
            case 5 -> 2;
            default -> 0;
        };
    }

    @Override
    public List<News> getItemBasedRecommend(Long userId, Integer limit) {
        List<Long> userNewsIds = userBehaviorMapper.findDistinctNewsIdsByUserId(userId);
        if (userNewsIds.isEmpty()) {
            List<News> hotNews = getHotRecommend(limit);
            for (News n : hotNews) {
                if (n.getCategoryId() != null && n.getCategoryId() <= 5) {
                    List<News> categoryNews = newsMapper.findByCategoryId(n.getCategoryId());
                    Set<Long> seen = new HashSet<>();
                    List<News> result = new ArrayList<>();
                    for (News cn : categoryNews) {
                        if (!seen.add(cn.getId())) continue;
                        result.add(cn);
                        if (result.size() >= limit) break;
                    }
                    return result;
                }
            }
            return hotNews;
        }

        Map<Long, Double> itemScores = new HashMap<>();
        Map<Long, Set<Long>> itemUsersCache = new HashMap<>();
        int processedCount = 0;
        int maxProcess = Math.min(userNewsIds.size(), 20);

        for (Long interactedNewsId : userNewsIds) {
            if (processedCount >= maxProcess) break;
            processedCount++;

            Set<Long> usersOfItem = itemUsersCache.computeIfAbsent(interactedNewsId, id -> {
                List<Long> userIds = userBehaviorMapper.findDistinctUserIdsByNewsId(id);
                return new HashSet<>(userIds);
            });

            if (usersOfItem.isEmpty()) continue;

            for (Long similarUser : usersOfItem) {
                if (similarUser.equals(userId)) continue;

                List<Long> similarUserNewsIds = userBehaviorMapper.findDistinctNewsIdsByUserId(similarUser);
                for (Long candidateNewsId : similarUserNewsIds) {
                    if (userNewsIds.contains(candidateNewsId)) continue;

                    double similarity = computeJaccardSimilarity(candidateNewsId, interactedNewsId, itemUsersCache, usersOfItem);
                    double score = similarity * getBehaviorWeightForNews(interactedNewsId, userId);
                    itemScores.merge(candidateNewsId, score, Double::sum);
                }
            }
        }

        List<Map.Entry<Long, Double>> sorted = itemScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toList());

        if (sorted.isEmpty()) {
            return getHotRecommend(limit);
        }

        List<Long> ids = sorted.stream().map(Map.Entry::getKey).collect(Collectors.toList());
        List<News> newsList = newsMapper.findByIds(ids);
        Map<Long, News> newsMap = newsList.stream().collect(Collectors.toMap(News::getId, n -> n));

        return ids.stream()
                .map(newsMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private double computeJaccardSimilarity(Long newsA, Long newsB, Map<Long, Set<Long>> cache, Set<Long> usersOfA) {
        Set<Long> usersOfB = cache.computeIfAbsent(newsB, id -> {
            List<Long> userIds = userBehaviorMapper.findDistinctUserIdsByNewsId(id);
            return new HashSet<>(userIds);
        });

        if (usersOfA.isEmpty() || usersOfB.isEmpty()) return 0.0;

        Set<Long> intersection = new HashSet<>(usersOfA);
        intersection.retainAll(usersOfB);

        Set<Long> union = new HashSet<>(usersOfA);
        union.addAll(usersOfB);

        return (double) intersection.size() / union.size();
    }

    private double getBehaviorWeightForNews(Long newsId, Long userId) {
        List<UserBehavior> behaviors = userBehaviorMapper.findByUserId(userId);
        double totalWeight = 0;
        for (UserBehavior b : behaviors) {
            if (b.getNewsId().equals(newsId)) {
                totalWeight += getBehaviorWeight(b.getBehaviorType());
            }
        }
        return totalWeight > 0 ? totalWeight : 1.0;
    }
}
