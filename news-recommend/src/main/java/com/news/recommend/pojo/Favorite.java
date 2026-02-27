package com.news.recommend.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Favorite {
    private Long id;
    private Long userId;
    private Long newsId;
    private LocalDateTime createTime;
    
    // 关联新闻信息
    private News news;
}
