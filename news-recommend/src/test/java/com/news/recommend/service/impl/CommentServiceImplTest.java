package com.news.recommend.service.impl;

import com.news.recommend.exception.BusinessException;
import com.news.recommend.mapper.CommentMapper;
import com.news.recommend.mapper.NewsMapper;
import com.news.recommend.pojo.Comment;
import com.news.recommend.pojo.News;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentMapper commentMapper;

    @Mock
    private NewsMapper newsMapper;

    @InjectMocks
    private CommentServiceImpl commentService;

    private News testNews;
    private Comment testComment;

    @BeforeEach
    void setUp() {
        testNews = new News();
        testNews.setId(10L);
        testNews.setTitle("Test News");

        testComment = new Comment();
        testComment.setId(1L);
        testComment.setNewsId(10L);
        testComment.setUserId(1L);
        testComment.setContent("Great article!");
    }

    @Test
    void shouldAddCommentSuccessfully() {
        when(newsMapper.findById(10L)).thenReturn(testNews);
        doNothing().when(commentMapper).insert(any(Comment.class));
        when(commentMapper.findById(any())).thenReturn(testComment);
        doNothing().when(newsMapper).incrementCommentCount(10L);

        Comment result = commentService.addComment(1L, 10L, null, "Great article!");

        assertNotNull(result);
        verify(commentMapper).insert(any(Comment.class));
        verify(newsMapper).incrementCommentCount(10L);
    }

    @Test
    void shouldThrowWhenNewsNotFoundForComment() {
        when(newsMapper.findById(999L)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> commentService.addComment(1L, 999L, null, "hello"));
        assertEquals("新闻不存在", ex.getMessage());
    }

    @Test
    void shouldThrowWhenContentEmpty() {
        when(newsMapper.findById(10L)).thenReturn(testNews);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> commentService.addComment(1L, 10L, null, "   "));
        assertEquals("评论内容不能为空", ex.getMessage());
    }

    @Test
    void shouldThrowWhenParentCommentNotFound() {
        when(newsMapper.findById(10L)).thenReturn(testNews);
        when(commentMapper.findById(99L)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> commentService.addComment(1L, 10L, 99L, "reply content"));
        assertEquals("回复的评论不存在", ex.getMessage());
    }

    @Test
    void shouldThrowWhenContentTooLong() {
        when(newsMapper.findById(10L)).thenReturn(testNews);
        String longContent = "a".repeat(2001);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> commentService.addComment(1L, 10L, null, longContent));
        assertEquals("评论内容过长，最多2000个字符", ex.getMessage());
    }

    @Test
    void shouldSanitizeXssContent() {
        when(newsMapper.findById(10L)).thenReturn(testNews);
        doNothing().when(commentMapper).insert(any(Comment.class));
        when(commentMapper.findById(any())).thenReturn(testComment);
        doNothing().when(newsMapper).incrementCommentCount(10L);

        Comment result = commentService.addComment(1L, 10L, null, "<script>alert('xss')</script>");

        assertNotNull(result);
        verify(commentMapper).insert(any(Comment.class));
    }

    @Test
    void shouldDeleteCommentSuccessfully() {
        when(commentMapper.findById(1L)).thenReturn(testComment);
        doNothing().when(commentMapper).deleteById(1L);
        doNothing().when(newsMapper).updateCommentCountDelta(10L, -1);

        assertDoesNotThrow(() -> commentService.deleteComment(1L, 1L));
        verify(commentMapper).deleteById(1L);
        verify(newsMapper).updateCommentCountDelta(10L, -1);
    }

    @Test
    void shouldThrowWhenDeleteOtherUsersComment() {
        when(commentMapper.findById(1L)).thenReturn(testComment);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> commentService.deleteComment(1L, 999L));
        assertEquals("无权删除此评论", ex.getMessage());
    }

    @Test
    void shouldLikeCommentSuccessfully() {
        when(commentMapper.findById(1L)).thenReturn(testComment);
        doNothing().when(commentMapper).insertCommentLike(1L, 1L);
        doNothing().when(commentMapper).updateLikeCount(1L, 1);

        assertDoesNotThrow(() -> commentService.likeComment(1L, 1L));
        verify(commentMapper).insertCommentLike(1L, 1L);
        verify(commentMapper).updateLikeCount(1L, 1);
    }

    @Test
    void shouldThrowWhenDuplicateLike() {
        when(commentMapper.findById(1L)).thenReturn(testComment);
        doThrow(new DuplicateKeyException("duplicate")).when(commentMapper).insertCommentLike(1L, 1L);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> commentService.likeComment(1L, 1L));
        assertEquals("已经点赞过了", ex.getMessage());
    }

    @Test
    void shouldUnlikeCommentSuccessfully() {
        when(commentMapper.deleteCommentLike(1L, 1L)).thenReturn(1);
        doNothing().when(commentMapper).updateLikeCount(1L, -1);

        assertDoesNotThrow(() -> commentService.unlikeComment(1L, 1L));
        verify(commentMapper).updateLikeCount(1L, -1);
    }

    @Test
    void shouldThrowWhenUnlikeNotLiked() {
        when(commentMapper.deleteCommentLike(1L, 1L)).thenReturn(0);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> commentService.unlikeComment(1L, 1L));
        assertEquals("未点赞此评论", ex.getMessage());
    }

    @Test
    void shouldGetNewsComments() {
        when(commentMapper.findByNewsId(eq(10L), any(), any())).thenReturn(List.of(testComment));
        when(commentMapper.countRootByNewsId(10L)).thenReturn(1L);

        var pageBean = commentService.getNewsComments(10L, 1L, 1, 10);

        assertNotNull(pageBean);
        assertEquals(1L, pageBean.getTotal());
    }
}
