package com.news.recommend.service.impl;

import com.news.recommend.mapper.FavoriteMapper;
import com.news.recommend.mapper.NewsMapper;
import com.news.recommend.pojo.Favorite;
import com.news.recommend.pojo.News;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceImplTest {

    @Mock
    private FavoriteMapper favoriteMapper;

    @Mock
    private NewsMapper newsMapper;

    @InjectMocks
    private FavoriteServiceImpl favoriteService;

    private News testNews;

    @BeforeEach
    void setUp() {
        testNews = new News();
        testNews.setId(10L);
        testNews.setTitle("Test News");
        testNews.setStatus(1);
    }

    @Test
    void shouldAddFavoriteSuccessfully() {
        when(newsMapper.findById(10L)).thenReturn(testNews);
        doNothing().when(favoriteMapper).insert(any(Favorite.class));
        doNothing().when(newsMapper).updateCollectCount(10L, 1);

        assertDoesNotThrow(() -> favoriteService.addFavorite(1L, 10L));
        verify(favoriteMapper).insert(any(Favorite.class));
        verify(newsMapper).updateCollectCount(10L, 1);
    }

    @Test
    void shouldThrowWhenNewsNotFound() {
        when(newsMapper.findById(999L)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> favoriteService.addFavorite(1L, 999L));
        assertEquals("新闻不存在", ex.getMessage());
    }

    @Test
    void shouldThrowWhenNewsDisabled() {
        testNews.setStatus(0);
        when(newsMapper.findById(10L)).thenReturn(testNews);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> favoriteService.addFavorite(1L, 10L));
        assertEquals("新闻已被下架", ex.getMessage());
    }

    @Test
    void shouldThrowWhenDuplicateFavorite() {
        when(newsMapper.findById(10L)).thenReturn(testNews);
        doThrow(new DuplicateKeyException("duplicate")).when(favoriteMapper).insert(any(Favorite.class));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> favoriteService.addFavorite(1L, 10L));
        assertEquals("已经收藏过了", ex.getMessage());
    }

    @Test
    void shouldRemoveFavoriteSuccessfully() {
        when(favoriteMapper.deleteByUserIdAndNewsId(1L, 10L)).thenReturn(1);
        doNothing().when(newsMapper).updateCollectCount(10L, -1);

        assertDoesNotThrow(() -> favoriteService.removeFavorite(1L, 10L));
        verify(newsMapper).updateCollectCount(10L, -1);
    }

    @Test
    void shouldThrowWhenFavorRemoveNotExists() {
        when(favoriteMapper.deleteByUserIdAndNewsId(1L, 999L)).thenReturn(0);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> favoriteService.removeFavorite(1L, 999L));
        assertEquals("未收藏该新闻", ex.getMessage());
    }

    @Test
    void shouldCheckIsFavorite() {
        when(favoriteMapper.findByUserIdAndNewsId(1L, 10L)).thenReturn(new Favorite());

        assertTrue(favoriteService.isFavorite(1L, 10L));
    }

    @Test
    void shouldCheckIsNotFavorite() {
        when(favoriteMapper.findByUserIdAndNewsId(1L, 999L)).thenReturn(null);

        assertFalse(favoriteService.isFavorite(1L, 999L));
    }
}
