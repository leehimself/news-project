package com.news.recommend.service.impl;

import com.news.recommend.exception.BusinessException;
import com.news.recommend.mapper.CommentMapper;
import com.news.recommend.mapper.NewsMapper;
import com.news.recommend.pojo.Comment;
import com.news.recommend.pojo.News;
import com.news.recommend.pojo.PageBean;
import com.news.recommend.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private NewsMapper newsMapper;

    @Override
    @Transactional
    public Comment addComment(Long userId, Long newsId, Long parentId, String content) {
        // 检查新闻是否存在
        News news = newsMapper.findById(newsId);
        if (news == null) {
            throw new RuntimeException("新闻不存在");
        }

        // 检查父评论是否存在（如果是回复）
        if (parentId != null) {
            Comment parentComment = commentMapper.findById(parentId);
            if (parentComment == null) {
                throw new RuntimeException("回复的评论不存在");
            }
        }

        // 内容安全检查（防止XSS）
        String safeContent = sanitizeContent(content);
        if (safeContent == null || safeContent.trim().isEmpty()) {
            throw new RuntimeException("评论内容不能为空");
        }

        // 创建评论
        Comment comment = new Comment();
        comment.setNewsId(newsId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setContent(safeContent);

        commentMapper.insert(comment);

        // 更新新闻评论数
        newsMapper.incrementCommentCount(newsId);

        // 返回完整的评论信息
        return commentMapper.findById(comment.getId());
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }

        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权删除此评论");
        }

        commentMapper.deleteById(commentId);
        newsMapper.updateCommentCountDelta(comment.getNewsId(), -1);
    }

    @Override
    @Transactional
    public void deleteCommentAdmin(Long commentId) {
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }
        commentMapper.deleteById(commentId);
        if (comment.getNewsId() != null) {
            newsMapper.updateCommentCountDelta(comment.getNewsId(), -1);
        }
    }

    @Override
    public PageBean<Comment> getNewsComments(Long newsId, Long currentUserId, Integer page, Integer pageSize) {
        int offset = (page - 1) * pageSize;

        List<Comment> comments = commentMapper.findByNewsId(newsId, offset, pageSize);

        if (!comments.isEmpty()) {
            List<Long> parentIds = comments.stream().map(Comment::getId).collect(java.util.stream.Collectors.toList());
            List<Comment> allReplies = commentMapper.findRepliesByParentIds(parentIds);

            java.util.Map<Long, List<Comment>> replyMap = allReplies.stream()
                    .collect(java.util.stream.Collectors.groupingBy(Comment::getParentId));

            List<Long> allCommentIds = new java.util.ArrayList<>(parentIds);
            for (Comment reply : allReplies) {
                allCommentIds.add(reply.getId());
            }

            java.util.Set<Long> likedIds = java.util.Collections.emptySet();
            if (currentUserId != null) {
                List<Long> likedList = commentMapper.findLikedCommentIds(allCommentIds, currentUserId);
                likedIds = likedList != null ? new java.util.HashSet<>(likedList) : java.util.Collections.emptySet();
            }

            for (Comment comment : comments) {
                List<Comment> replies = replyMap.getOrDefault(comment.getId(), java.util.Collections.emptyList());
                comment.setReplies(replies);
                comment.setIsLiked(likedIds.contains(comment.getId()));

                for (Comment reply : replies) {
                    reply.setIsLiked(likedIds.contains(reply.getId()));
                }
            }
        }

        Long total = commentMapper.countRootByNewsId(newsId);

        PageBean<Comment> pageBean = new PageBean<>();
        pageBean.setTotal(total);
        pageBean.setRows(comments);

        return pageBean;
    }

    @Override
    @Transactional
    public void likeComment(Long commentId, Long userId) {
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        try {
            commentMapper.insertCommentLike(commentId, userId);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            throw new RuntimeException("已经点赞过了");
        }

        commentMapper.updateLikeCount(commentId, 1);
    }

    @Override
    @Transactional
    public void unlikeComment(Long commentId, Long userId) {
        int deleted = commentMapper.deleteCommentLike(commentId, userId);
        if (deleted == 0) {
            throw new RuntimeException("未点赞此评论");
        }

        commentMapper.updateLikeCount(commentId, -1);
    }

    @Override
    public Long getCommentCount(Long newsId) {
        return commentMapper.countByNewsId(newsId);
    }

    @Override
    public List<Comment> findByUserId(Long userId) {
        return commentMapper.findByUserId(userId);
    }

    private String sanitizeContent(String content) {
        if (content == null) {
            return null;
        }
        if (content.length() > 2000) {
            throw new RuntimeException("评论内容过长，最多2000个字符");
        }
        return content
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }
}
