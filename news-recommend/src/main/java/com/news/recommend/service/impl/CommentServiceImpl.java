package com.news.recommend.service.impl;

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
            throw new RuntimeException("评论不存在");
        }

        // 检查是否是评论作者
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此评论");
        }

        commentMapper.deleteById(commentId);
    }

    @Override
    public PageBean<Comment> getNewsComments(Long newsId, Long currentUserId, Integer page, Integer pageSize) {
        // 计算偏移量
        int offset = (page - 1) * pageSize;

        // 查询一级评论
        List<Comment> comments = commentMapper.findByNewsId(newsId, offset, pageSize);

        // 为每条评论查询回复和点赞状态
        for (Comment comment : comments) {
            // 查询回复列表
            List<Comment> replies = commentMapper.findRepliesByParentId(comment.getId());
            comment.setReplies(replies);

            // 检查当前用户是否点赞
            if (currentUserId != null) {
                Integer likeCount = commentMapper.checkUserLike(comment.getId(), currentUserId);
                comment.setIsLiked(likeCount != null && likeCount > 0);
            } else {
                comment.setIsLiked(false);
            }

            // 为回复也检查点赞状态
            for (Comment reply : replies) {
                if (currentUserId != null) {
                    Integer replyLikeCount = commentMapper.checkUserLike(reply.getId(), currentUserId);
                    reply.setIsLiked(replyLikeCount != null && replyLikeCount > 0);
                } else {
                    reply.setIsLiked(false);
                }
            }
        }

        // 查询总数
        Long total = commentMapper.countRootByNewsId(newsId);

        // 封装分页结果
        PageBean<Comment> pageBean = new PageBean<>();
        pageBean.setTotal(total);
        pageBean.setRows(comments);

        return pageBean;
    }

    @Override
    @Transactional
    public void likeComment(Long commentId, Long userId) {
        // 检查评论是否存在
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        // 检查是否已经点赞
        Integer count = commentMapper.checkUserLike(commentId, userId);
        if (count != null && count > 0) {
            throw new RuntimeException("已经点赞过了");
        }

        // 添加点赞记录
        commentMapper.insertCommentLike(commentId, userId);

        // 更新评论点赞数
        commentMapper.updateLikeCount(commentId, 1);
    }

    @Override
    @Transactional
    public void unlikeComment(Long commentId, Long userId) {
        // 检查是否已经点赞
        Integer count = commentMapper.checkUserLike(commentId, userId);
        if (count == null || count == 0) {
            throw new RuntimeException("未点赞此评论");
        }

        // 删除点赞记录
        commentMapper.deleteCommentLike(commentId, userId);

        // 更新评论点赞数
        commentMapper.updateLikeCount(commentId, -1);
    }

    @Override
    public Long getCommentCount(Long newsId) {
        return commentMapper.countByNewsId(newsId);
    }

    /**
     * 内容安全处理，防止XSS攻击
     */
    private String sanitizeContent(String content) {
        if (content == null) {
            return null;
        }
        // 转义HTML特殊字符
        return content
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;")
                .replace("/", "&#x2F;");
    }
}
