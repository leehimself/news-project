package com.news.recommend.service;

import com.news.recommend.pojo.Comment;
import com.news.recommend.pojo.PageBean;

public interface CommentService {
    
    // 添加评论
    Comment addComment(Long userId, Long newsId, Long parentId, String content);
    
    // 删除评论
    void deleteComment(Long commentId, Long userId);
    
    // 获取新闻评论列表（分页）
    PageBean<Comment> getNewsComments(Long newsId, Long currentUserId, Integer page, Integer pageSize);
    
    // 点赞评论
    void likeComment(Long commentId, Long userId);
    
    // 取消点赞
    void unlikeComment(Long commentId, Long userId);
    
    // 获取评论数量
    Long getCommentCount(Long newsId);
}
