package com.news.recommend.controller;

import com.news.recommend.pojo.Comment;
import com.news.recommend.pojo.PageBean;
import com.news.recommend.pojo.Result;
import com.news.recommend.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping
    public Result<Comment> addComment(@RequestBody Map<String, Object> params) {
        try {
            // 参数校验
            if (params.get("userId") == null) {
                return Result.error("用户ID不能为空");
            }
            if (params.get("newsId") == null) {
                return Result.error("新闻ID不能为空");
            }
            if (params.get("content") == null || params.get("content").toString().trim().isEmpty()) {
                return Result.error("评论内容不能为空");
            }

            Long userId = Long.valueOf(params.get("userId").toString());
            Long newsId = Long.valueOf(params.get("newsId").toString());
            
            // 安全处理 parentId，避免空字符串导致 NumberFormatException
            Long parentId = null;
            Object parentIdObj = params.get("parentId");
            if (parentIdObj != null && !parentIdObj.toString().trim().isEmpty()) {
                parentId = Long.valueOf(parentIdObj.toString());
            }
            
            String content = params.get("content").toString().trim();

            Comment comment = commentService.addComment(userId, newsId, parentId, content);
            return Result.success(comment);
        } catch (NumberFormatException e) {
            return Result.error("参数格式错误：用户ID或新闻ID格式不正确");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("评论提交失败：" + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteComment(@PathVariable Long id, @RequestParam Long userId) {
        try {
            commentService.deleteComment(id, userId);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/news/{newsId}")
    public Result<PageBean<Comment>> getNewsComments(
            @PathVariable Long newsId,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            PageBean<Comment> pageBean = commentService.getNewsComments(newsId, userId, page, pageSize);
            return Result.success(pageBean);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/like")
    public Result<String> likeComment(@RequestBody Map<String, Object> params) {
        try {
            Long commentId = Long.valueOf(params.get("commentId").toString());
            Long userId = Long.valueOf(params.get("userId").toString());

            commentService.likeComment(commentId, userId);
            return Result.success("点赞成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/unlike")
    public Result<String> unlikeComment(@RequestBody Map<String, Object> params) {
        try {
            Long commentId = Long.valueOf(params.get("commentId").toString());
            Long userId = Long.valueOf(params.get("userId").toString());

            commentService.unlikeComment(commentId, userId);
            return Result.success("取消点赞成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/count/{newsId}")
    public Result<Map<String, Object>> getCommentCount(@PathVariable Long newsId) {
        try {
            Long count = commentService.getCommentCount(newsId);
            Map<String, Object> data = new HashMap<>();
            data.put("count", count);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
