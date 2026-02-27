package com.news.recommend.controller;

import com.news.recommend.pojo.Result;
import com.news.recommend.pojo.UserBehavior;
import com.news.recommend.service.UserBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/behavior")
public class UserBehaviorController {

    @Autowired
    private UserBehaviorService userBehaviorService;

    @PostMapping("/record")
    public Result<String> recordBehavior(
            @RequestParam Long userId,
            @RequestParam Long newsId,
            @RequestParam Integer behaviorType,
            @RequestParam(required = false, defaultValue = "0") Integer duration) {
        userBehaviorService.recordBehavior(userId, newsId, behaviorType, duration);
        return Result.success("记录成功");
    }

    @GetMapping("/user/{userId}")
    public Result<List<UserBehavior>> getUserBehaviors(@PathVariable Long userId) {
        List<UserBehavior> behaviors = userBehaviorService.getUserBehaviors(userId);
        return Result.success(behaviors);
    }

    @GetMapping("/user/{userId}/type/{behaviorType}")
    public Result<List<UserBehavior>> getUserBehaviorsByType(
            @PathVariable Long userId,
            @PathVariable Integer behaviorType) {
        List<UserBehavior> behaviors = userBehaviorService.getUserBehaviorsByType(userId, behaviorType);
        return Result.success(behaviors);
    }
}
