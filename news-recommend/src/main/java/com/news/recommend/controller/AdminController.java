package com.news.recommend.controller;

import com.news.recommend.pojo.*;
import com.news.recommend.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private NewsService newsService;

    @Autowired
    private UserService userService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private RecommendService recommendService;

    @GetMapping("/news")
    public Result<PageBean<News>> getNewsList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        try {
            List<News> filteredNews;
            long total;

            if (keyword != null && !keyword.isEmpty()) {
                filteredNews = newsService.searchByKeyword(keyword);
            } else {
                filteredNews = newsService.findAll();
            }
            total = filteredNews.size();

            if (categoryId != null) {
                List<News> byCategory = new ArrayList<>();
                for (News news : filteredNews) {
                    if (categoryId.equals(news.getCategoryId())) {
                        byCategory.add(news);
                    }
                }
                filteredNews = byCategory;
                total = filteredNews.size();
            }

            int start = (page - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) total);
            List<News> pageData = start < total ? filteredNews.subList(start, end) : new ArrayList<>();

            PageBean<News> pageBean = new PageBean<>();
            pageBean.setTotal(total);
            pageBean.setRows(pageData);

            return Result.success(pageBean);
        } catch (Exception e) {
            logger.error("获取新闻列表失败", e);
            return Result.error("获取新闻列表失败");
        }
    }

    @DeleteMapping("/news/{id}")
    public Result<String> deleteNews(@PathVariable Long id) {
        try {
            newsService.deleteNews(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            logger.error("删除新闻失败", e);
            return Result.error("删除失败");
        }
    }

    @DeleteMapping("/news/batch")
    public Result<String> batchDeleteNews(@RequestBody Map<String, List<Long>> params) {
        try {
            List<Long> ids = params.get("ids");
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要删除的新闻");
            }
            int deleted = 0;
            for (Long id : ids) {
                if (id != null) {
                    try {
                        newsService.deleteNews(id);
                        deleted++;
                    } catch (Exception e) {
                        logger.warn("删除新闻 {} 失败", id, e);
                    }
                }
            }
            return Result.success("共删除 " + deleted + " 条新闻");
        } catch (Exception e) {
            logger.error("批量删除失败", e);
            return Result.error("批量删除失败");
        }
    }

    @PostMapping("/news")
    public Result<String> addNews(@RequestBody News news) {
        try {
            if (news == null || news.getTitle() == null || news.getTitle().isEmpty()) {
                return Result.error("新闻标题不能为空");
            }
            newsService.addNews(news);
            recommendService.refreshHotNewsCache();
            return Result.success("新闻发布成功");
        } catch (Exception e) {
            logger.error("发布新闻失败", e);
            return Result.error("发布失败");
        }
    }

    @PutMapping("/news/{id}")
    public Result<String> updateNews(@PathVariable Long id, @RequestBody News news) {
        try {
            if (news == null) {
                return Result.error("新闻数据不能为空");
            }
            news.setId(id);
            newsService.updateNews(news);
            return Result.success("更新成功");
        } catch (Exception e) {
            logger.error("更新新闻失败", e);
            return Result.error("更新失败");
        }
    }

    @PutMapping("/news/{id}/metrics")
    public Result<String> updateNewsMetrics(@PathVariable Long id, @RequestBody Map<String, Object> metrics) {
        try {
            if (metrics == null || metrics.isEmpty()) {
                return Result.error("更新数据不能为空");
            }

            News news = newsService.findById(id);
            if (news == null) {
                return Result.error("新闻不存在");
            }

            if (metrics.containsKey("viewCount")) {
                news.setViewCount(((Number) metrics.get("viewCount")).intValue());
            }
            if (metrics.containsKey("likeCount")) {
                news.setLikeCount(((Number) metrics.get("likeCount")).intValue());
            }
            if (metrics.containsKey("commentCount")) {
                news.setCommentCount(((Number) metrics.get("commentCount")).intValue());
            }
            if (metrics.containsKey("collectCount")) {
                news.setCollectCount(((Number) metrics.get("collectCount")).intValue());
            }
            if (metrics.containsKey("shareCount")) {
                news.setShareCount(((Number) metrics.get("shareCount")).intValue());
            }
            if (metrics.containsKey("hotScore")) {
                news.setHotScore(((Number) metrics.get("hotScore")).doubleValue());
            }

            newsService.updateNews(news);
            recommendService.updateHotScore(id);

            return Result.success("更新成功");
        } catch (Exception e) {
            logger.error("更新指标失败", e);
            return Result.error("更新失败");
        }
    }

    @GetMapping("/users")
    public Result<PageBean<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            List<User> allUsers = userService.findAll();
            List<User> filteredUsers = new ArrayList<>();

            for (User user : allUsers) {
                boolean match = true;
                if (username != null && !username.isEmpty()) {
                    String userUsername = user.getUsername();
                    String userNickname = user.getNickname();
                    if ((userUsername == null || !userUsername.contains(username))
                            && (userNickname == null || !userNickname.contains(username))) {
                        match = false;
                    }
                }
                if (match && startTime != null && !startTime.isEmpty() && user.getCreateTime() != null) {
                    try {
                        if (user.getCreateTime().isBefore(LocalDateTime.parse(startTime))) {
                            match = false;
                        }
                    } catch (Exception ignored) {
                        logger.debug("时间格式解析失败: {}", startTime);
                    }
                }
                if (match && endTime != null && !endTime.isEmpty() && user.getCreateTime() != null) {
                    try {
                        if (user.getCreateTime().isAfter(LocalDateTime.parse(endTime))) {
                            match = false;
                        }
                    } catch (Exception ignored) {
                        logger.debug("时间格式解析失败: {}", endTime);
                    }
                }
                if (match) {
                    filteredUsers.add(user);
                }
            }

            long total = filteredUsers.size();
            int start = (page - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) total);
            List<User> pageData = start < total ? filteredUsers.subList(start, end) : new ArrayList<>();

            PageBean<User> pageBean = new PageBean<>();
            pageBean.setTotal(total);
            pageBean.setRows(pageData);

            return Result.success(pageBean);
        } catch (Exception e) {
            logger.error("获取用户列表失败", e);
            return Result.error("获取用户列表失败");
        }
    }

    @DeleteMapping("/users/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            logger.error("删除用户失败", e);
            return Result.error("删除失败");
        }
    }

    @DeleteMapping("/users/batch")
    public Result<String> batchDeleteUsers(@RequestBody Map<String, List<Long>> params) {
        try {
            List<Long> ids = params.get("ids");
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要删除的用户");
            }
            int deleted = 0;
            for (Long id : ids) {
                if (id != null) {
                    try {
                        userService.deleteUser(id);
                        deleted++;
                    } catch (Exception e) {
                        logger.warn("删除用户 {} 失败", id, e);
                    }
                }
            }
            return Result.success("共删除 " + deleted + " 个用户");
        } catch (Exception e) {
            logger.error("批量删除失败", e);
            return Result.error("批量删除失败");
        }
    }

    @GetMapping("/users/{userId}/comments")
    public Result<PageBean<Comment>> getUserComments(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            List<Comment> allComments = commentService.findByUserId(userId);
            if (allComments == null) {
                allComments = new ArrayList<>();
            }

            long total = allComments.size();
            int start = (page - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) total);
            List<Comment> pageData = start < total ? allComments.subList(start, end) : new ArrayList<>();

            PageBean<Comment> pageBean = new PageBean<>();
            pageBean.setTotal(total);
            pageBean.setRows(pageData);

            return Result.success(pageBean);
        } catch (Exception e) {
            logger.error("获取评论列表失败", e);
            return Result.error("获取评论列表失败");
        }
    }

    @DeleteMapping("/comments/{id}")
    public Result<String> deleteComment(@PathVariable Long id) {
        try {
            commentService.deleteCommentAdmin(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            logger.error("删除评论失败", e);
            return Result.error("删除失败");
        }
    }

    @DeleteMapping("/comments/batch")
    public Result<String> batchDeleteComments(@RequestBody Map<String, List<Long>> params) {
        try {
            List<Long> ids = params.get("ids");
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要删除的评论");
            }
            int deleted = 0;
            for (Long id : ids) {
                if (id != null) {
                    try {
                        commentService.deleteCommentAdmin(id);
                        deleted++;
                    } catch (Exception e) {
                        logger.warn("删除评论 {} 失败", id, e);
                    }
                }
            }
            return Result.success("共删除 " + deleted + " 条评论");
        } catch (Exception e) {
            logger.error("批量删除失败", e);
            return Result.error("批量删除失败");
        }
    }

    @GetMapping("/logs")
    public Result<PageBean<Map<String, Object>>> getOperationLogs(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<Map<String, Object>> logs = new ArrayList<>();
        long total = 0;
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, (int) total);
        List<Map<String, Object>> pageData = new ArrayList<>();

        PageBean<Map<String, Object>> pageBean = new PageBean<>();
        pageBean.setTotal(total);
        pageBean.setRows(pageData);

        return Result.success(pageBean);
    }
}