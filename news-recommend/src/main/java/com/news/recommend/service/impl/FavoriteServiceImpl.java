package com.news.recommend.service.impl;

import com.news.recommend.mapper.FavoriteMapper;
import com.news.recommend.mapper.NewsMapper;
import com.news.recommend.pojo.Favorite;
import com.news.recommend.pojo.News;
import com.news.recommend.pojo.PageBean;
import com.news.recommend.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private NewsMapper newsMapper;

    @Override
    @Transactional
    public void addFavorite(Long userId, Long newsId) {
        News news = newsMapper.findById(newsId);
        if (news == null) {
            throw new RuntimeException("新闻不存在");
        }
        if (news.getStatus() != 1) {
            throw new RuntimeException("新闻已被下架");
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setNewsId(newsId);
        favorite.setCreateTime(LocalDateTime.now());
        try {
            favoriteMapper.insert(favorite);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            throw new RuntimeException("已经收藏过了");
        }

        newsMapper.updateCollectCount(newsId, 1);
    }

    @Override
    @Transactional
    public void removeFavorite(Long userId, Long newsId) {
        int deleted = favoriteMapper.deleteByUserIdAndNewsId(userId, newsId);
        if (deleted == 0) {
            throw new RuntimeException("未收藏该新闻");
        }

        newsMapper.updateCollectCount(newsId, -1);
    }

    @Override
    public boolean isFavorite(Long userId, Long newsId) {
        Favorite favorite = favoriteMapper.findByUserIdAndNewsId(userId, newsId);
        return favorite != null;
    }

    @Override
    public PageBean<Favorite> getUserFavorites(Long userId, Integer page, Integer pageSize) {
        // 计算偏移量
        int offset = (page - 1) * pageSize;
        
        // 查询收藏列表
        List<Favorite> list = favoriteMapper.findByUserIdWithNews(userId, offset, pageSize);
        
        // 查询总数
        Long total = favoriteMapper.countByUserId(userId);
        
        // 封装分页结果
        PageBean<Favorite> pageBean = new PageBean<>();
        pageBean.setTotal(total);
        pageBean.setRows(list);
        
        return pageBean;
    }

    @Override
    public Long getFavoriteCount(Long userId) {
        return favoriteMapper.countByUserId(userId);
    }
}
