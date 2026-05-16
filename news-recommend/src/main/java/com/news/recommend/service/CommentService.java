package com.news.recommend.service;

import com.news.recommend.pojo.Comment;
import com.news.recommend.pojo.PageBean;

import java.util.List;

public interface CommentService {

    Comment addComment(Long userId, Long newsId, Long parentId, String content);

    void deleteComment(Long commentId, Long userId);

    void deleteCommentAdmin(Long commentId);

    PageBean<Comment> getNewsComments(Long newsId, Long currentUserId, Integer page, Integer pageSize);

    List<Comment> findByUserId(Long userId);

    void likeComment(Long commentId, Long userId);

    void unlikeComment(Long commentId, Long userId);

    Long getCommentCount(Long newsId);
}
