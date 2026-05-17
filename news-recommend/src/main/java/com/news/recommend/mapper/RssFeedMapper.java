package com.news.recommend.mapper;

import com.news.recommend.pojo.RssFeed;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface RssFeedMapper {

    List<RssFeed> findAll();

    List<RssFeed> findActive();

    RssFeed findById(@Param("id") Long id);

    void insert(RssFeed feed);

    void update(RssFeed feed);

    void deleteById(@Param("id") Long id);

    void updateLastFetchTime(@Param("id") Long id, @Param("time") java.time.LocalDateTime time);
}
