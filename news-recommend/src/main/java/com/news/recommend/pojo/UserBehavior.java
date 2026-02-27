package com.news.recommend.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserBehavior {
    private Long id;
    private Long userId;
    private Long newsId;
    private Integer behaviorType;
    private Integer duration;
    private LocalDateTime createTime;
}
