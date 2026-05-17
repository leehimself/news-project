package com.news.recommend.controller;

import com.news.recommend.pojo.Result;
import com.news.recommend.service.RssFetchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 公开RSS触发控制器 — 供前端页面刷新时调用
 * 5分钟冷却，防止频繁触发
 */
@RestController
@RequestMapping("/api/rss")
public class RssTriggerController {

    private static final Logger logger = LoggerFactory.getLogger(RssTriggerController.class);
    private static final Duration COOLDOWN = Duration.ofMinutes(5);

    // 内存级冷却 — 上次触发时间
    private final AtomicReference<LocalDateTime> lastFetchTime = new AtomicReference<>(null);

    @Autowired
    private RssFetchService rssFetchService;

    @PostMapping("/trigger")
    public Result<Map<String, Object>> trigger() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime last = lastFetchTime.get();

        Map<String, Object> data = new HashMap<>();

        if (last != null) {
            long secondsSince = Duration.between(last, now).getSeconds();
            long cooldownRemaining = COOLDOWN.getSeconds() - secondsSince;
            if (cooldownRemaining > 0) {
                data.put("triggered", false);
                data.put("message", "冷却中，上次抓取于 " + last);
                data.put("cooldownSeconds", cooldownRemaining);
                return Result.success(data);
            }
        }

        // 尝试设置新的触发时间（CAS 防止并发）
        if (!lastFetchTime.compareAndSet(last, now)) {
            data.put("triggered", false);
            data.put("message", "其他请求正在抓取中");
            return Result.success(data);
        }

        // 异步执行抓取（不阻塞HTTP响应）
        new Thread(() -> {
            try {
                logger.info("[RSS Trigger] 页面刷新触发RSS抓取...");
                Map<String, Object> result = rssFetchService.fetchAllActiveFeeds();
                logger.info("[RSS Trigger] 抓取完成: {}", result);
            } catch (Exception e) {
                logger.error("[RSS Trigger] 抓取失败", e);
                // 失败不重置冷却时间，允许下次重试
                lastFetchTime.set(null);
            }
        }).start();

        data.put("triggered", true);
        data.put("message", "RSS抓取已触发，预计1-3分钟完成");
        data.put("cooldownSeconds", COOLDOWN.getSeconds());
        return Result.success(data);
    }
}
