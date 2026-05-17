package com.news.recommend.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RssFeed {
    private Long id;
    private String name;
    private String url;
    private Long categoryId;
    private Integer status;
    private Integer fetchInterval;
    private LocalDateTime lastFetchTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
