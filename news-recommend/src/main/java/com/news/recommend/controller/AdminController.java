package com.news.recommend.controller;

import com.news.recommend.mapper.CommentMapper;
import com.news.recommend.mapper.NewsMapper;
import com.news.recommend.mapper.UserMapper;
import com.news.recommend.pojo.*;
import com.news.recommend.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private NewsMapper newsMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private RecommendService recommendService;

    @GetMapping("/news")
    public Result<PageBean<News>> getNewsList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        try {
            List<News> allNews = newsMapper.findAll();
            List<News> filteredNews = new ArrayList<>();

            for (News news : allNews) {
                boolean match = true;
                if (keyword != null && !keyword.isEmpty()) {
                    String title = news.getTitle();
                    String content = news.getContent();
                    if ((title == null || !title.contains(keyword)) && 
                        (content == null || !content.contains(keyword))) {
                        match = false;
                    }
                }
                if (categoryId != null && !categoryId.equals(news.getCategoryId())) {
                    match = false;
                }
                if (match) {
                    filteredNews.add(news);
                }
            }

            long total = filteredNews.size();
            int start = (page - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) total);
            List<News> pageData = start < total ? filteredNews.subList(start, end) : new ArrayList<>();

            PageBean<News> pageBean = new PageBean<>();
            pageBean.setTotal(total);
            pageBean.setRows(pageData);

            return Result.success(pageBean);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取新闻列表失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/news/{id}")
    public Result<String> deleteNews(@PathVariable Long id) {
        try {
            newsMapper.deleteById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/news/batch")
    public Result<String> batchDeleteNews(@RequestBody Map<String, List<Long>> params) {
        try {
            List<Long> ids = params.get("ids");
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要删除的新闻");
            }
            for (Long id : ids) {
                if (id != null) {
                    newsMapper.deleteById(id);
                }
            }
            return Result.success("批量删除成功，共删除 " + ids.size() + " 条新闻");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量删除失败：" + e.getMessage());
        }
    }

    @PutMapping("/news/{id}")
    public Result<String> updateNews(@PathVariable Long id, @RequestBody News news) {
        try {
            if (news == null) {
                return Result.error("新闻数据不能为空");
            }
            news.setId(id);
            newsMapper.update(news);
            return Result.success("更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新失败：" + e.getMessage());
        }
    }

    @PutMapping("/news/{id}/metrics")
    public Result<String> updateNewsMetrics(@PathVariable Long id, @RequestBody Map<String, Object> metrics) {
        try {
            if (metrics == null || metrics.isEmpty()) {
                return Result.error("更新数据不能为空");
            }
            
            News news = newsMapper.findById(id);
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

            newsMapper.update(news);
            recommendService.updateHotScore(id);

            return Result.success("更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新失败：" + e.getMessage());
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
            List<User> allUsers = userMapper.findAll();
            List<User> filteredUsers = new ArrayList<>();

            for (User user : allUsers) {
                boolean match = true;
                if (username != null && !username.isEmpty()) {
                    String userUsername = user.getUsername();
                    String userNickname = user.getNickname();
                    if ((userUsername == null || !userUsername.contains(username)) && 
                        (userNickname == null || !userNickname.contains(username))) {
                        match = false;
                    }
                }
                LocalDateTime createTime = user.getCreateTime();
                if (startTime != null && !startTime.isEmpty() && createTime != null) {
                    try {
                        if (createTime.isBefore(LocalDateTime.parse(startTime))) {
                            match = false;
                        }
                    } catch (Exception e) {
                        return Result.error("开始时间格式错误");
                    }
                }
                if (endTime != null && !endTime.isEmpty() && createTime != null) {
                    try {
                        if (createTime.isAfter(LocalDateTime.parse(endTime))) {
                            match = false;
                        }
                    } catch (Exception e) {
                        return Result.error("结束时间格式错误");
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
            e.printStackTrace();
            return Result.error("获取用户列表失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/users/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        try {
            if (id == null) {
                return Result.error("用户ID不能为空");
            }
            userMapper.deleteById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/users/batch")
    public Result<String> batchDeleteUsers(@RequestBody Map<String, List<Long>> params) {
        try {
            List<Long> ids = params.get("ids");
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要删除的用户");
            }
            for (Long id : ids) {
                if (id != null) {
                    userMapper.deleteById(id);
                }
            }
            return Result.success("批量删除成功，共删除 " + ids.size() + " 个用户");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量删除失败：" + e.getMessage());
        }
    }

    @GetMapping("/users/{userId}/comments")
    public Result<PageBean<Comment>> getUserComments(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            if (userId == null) {
                return Result.error("用户ID不能为空");
            }
            
            List<Comment> allComments = commentMapper.findByUserId(userId);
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
            e.printStackTrace();
            return Result.error("获取评论列表失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/comments/{id}")
    public Result<String> deleteComment(@PathVariable Long id) {
        try {
            if (id == null) {
                return Result.error("评论ID不能为空");
            }
            commentMapper.deleteById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/comments/batch")
    public Result<String> batchDeleteComments(@RequestBody Map<String, List<Long>> params) {
        try {
            List<Long> ids = params.get("ids");
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要删除的评论");
            }
            for (Long id : ids) {
                if (id != null) {
                    commentMapper.deleteById(id);
                }
            }
            return Result.success("批量删除成功，共删除 " + ids.size() + " 条评论");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量删除失败：" + e.getMessage());
        }
    }

    @GetMapping("/logs")
    public Result<PageBean<Map<String, Object>>> getOperationLogs(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            List<Map<String, Object>> logs = new ArrayList<>();

            Map<String, Object> log1 = new HashMap<>();
            log1.put("id", 1);
            log1.put("operator", "admin");
            log1.put("operation", "删除新闻");
            log1.put("details", "删除新闻ID: 1");
            log1.put("ip", "192.168.1.100");
            log1.put("createTime", LocalDateTime.now().minusHours(1));

            Map<String, Object> log2 = new HashMap<>();
            log2.put("id", 2);
            log2.put("operator", "admin");
            log2.put("operation", "更新用户");
            log2.put("details", "更新用户ID: 2 的昵称");
            log2.put("ip", "192.168.1.100");
            log2.put("createTime", LocalDateTime.now().minusHours(2));

            logs.add(log1);
            logs.add(log2);

            long total = logs.size();
            int start = (page - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) total);
            List<Map<String, Object>> pageData = start < total ? logs.subList(start, end) : new ArrayList<>();

            PageBean<Map<String, Object>> pageBean = new PageBean<>();
            pageBean.setTotal(total);
            pageBean.setRows(pageData);

            return Result.success(pageBean);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取操作日志失败：" + e.getMessage());
        }
    }
}
