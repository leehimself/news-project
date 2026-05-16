package com.news.recommend.mapper;

import com.news.recommend.pojo.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {
    
    // 添加评论
    void insert(Comment comment);
    
    // 根据ID查询评论
    Comment findById(@Param("id") Long id);
    
    // 根据用户ID查询评论
    List<Comment> findByUserId(@Param("userId") Long userId);
    
    // 查询新闻的一级评论（分页）
    List<Comment> findByNewsId(@Param("newsId") Long newsId, @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    // 查询评论的回复列表
    List<Comment> findRepliesByParentId(@Param("parentId") Long parentId);
    
    // 批量查询评论的回复列表
    List<Comment> findRepliesByParentIds(@Param("parentIds") List<Long> parentIds);

    // 批量查询用户点赞的评论ID集合
    List<Long> findLikedCommentIds(@Param("commentIds") List<Long> commentIds, @Param("userId") Long userId);

    // 统计新闻的评论数量
    Long countByNewsId(@Param("newsId") Long newsId);
    
    // 统计一级评论数量
    Long countRootByNewsId(@Param("newsId") Long newsId);
    
    // 删除评论（软删除）
    void deleteById(@Param("id") Long id);
    
    // 更新评论点赞数
    void updateLikeCount(@Param("id") Long id, @Param("delta") Integer delta);
    
    // 查询用户是否点赞评论
    Integer checkUserLike(@Param("commentId") Long commentId, @Param("userId") Long userId);
    
    // 添加评论点赞
    void insertCommentLike(@Param("commentId") Long commentId, @Param("userId") Long userId);
    
    // 取消评论点赞，返回受影响行数
    int deleteCommentLike(@Param("commentId") Long commentId, @Param("userId") Long userId);
    
}
