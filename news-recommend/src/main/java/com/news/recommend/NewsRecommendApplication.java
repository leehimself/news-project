package com.news.recommend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
@MapperScan("com.news.recommend.mapper")
public class NewsRecommendApplication {

    public static void main(String[] args) {
        SpringApplication.run(NewsRecommendApplication.class, args);
    }
}
