package com.news.recommend.controller;

import com.news.recommend.mapper.CommentMapper;
import com.news.recommend.mapper.NewsMapper;
import com.news.recommend.mapper.UserBehaviorMapper;
import com.news.recommend.mapper.UserMapper;
import com.news.recommend.pojo.Comment;
import com.news.recommend.pojo.News;
import com.news.recommend.pojo.Result;
import com.news.recommend.pojo.User;
import com.news.recommend.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/data-update")
@Profile("dev")
public class DataUpdateController {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private NewsMapper newsMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @Autowired
    private RecommendService recommendService;

    private static final List<String> REALISTIC_COMMENTS = Arrays.asList(
            "这篇文章写得很有深度，观点很独到！",
            "非常赞同作者的看法，分析得很到位。",
            "这个话题很有意思，希望能看到更多相关报道。",
            "感谢分享，学到了很多新知识。",
            "文章内容详实，数据支撑充分，值得一看。",
            "这个观点很新颖，让我有了新的思考。",
            "期待后续的跟进报道。",
            "写得真好，通俗易懂，容易理解。",
            "这个问题的确值得关注，希望能得到解决。",
            "分析很透彻，逻辑清晰，点赞！",
            "这个话题很有争议性，希望能看到更多不同观点。",
            "文章结构很好，层次分明。",
            "这个发现太重要了，对行业发展有很大影响。",
            "希望能有更多这样的深度报道。",
            "作者的专业水平很高，分析很专业。",
            "这个案例很有代表性，值得学习。",
            "文章很有启发性，让我受益匪浅。",
            "期待看到更多相关领域的报道。",
            "这个问题的解决方案很有创意。",
            "文章数据详实，论证充分，很有说服力。",
            "这个趋势值得关注，对行业影响深远。",
            "分析很客观，没有偏颇，很难得。",
            "这个观点很务实，接地气。",
            "文章语言生动，读起来很轻松。",
            "这个发现很有价值，值得深入研究。",
            "感谢作者的辛勤付出，写得很棒！",
            "这个话题很热门，讨论很热烈。",
            "文章角度很新颖，让人眼前一亮。",
            "这个问题的确需要引起重视。",
            "分析很全面，考虑得很周到。"
    );

    private static final List<String> REPLY_COMMENTS = Arrays.asList(
            "说得对！",
            "我也这么认为。",
            "有道理！",
            "同意你的观点。",
            "确实如此。",
            "分析得很好！",
            "很赞同。",
            "说得很有道理。",
            "支持你的看法。",
            "这个观点很棒！"
    );

    @PostMapping("/generate-comments")
    public Result<String> generateComments() {
        try {
            List<News> newsList = newsMapper.findAll();
            List<User> userList = userMapper.findAll();

            if (newsList.isEmpty() || userList.isEmpty()) {
                return Result.error("新闻或用户数据为空");
            }

            Map<Long, Integer> newsCommentCount = new HashMap<>();
            int totalComments = 0;
            Random random = new Random();

            for (News news : newsList) {
                int commentCount = 5 + random.nextInt(15);
                newsCommentCount.put(news.getId(), 0);

                for (int i = 0; i < commentCount; i++) {
                    Comment comment = new Comment();
                    comment.setNewsId(news.getId());
                    comment.setUserId(userList.get(random.nextInt(userList.size())).getId());
                    comment.setContent(REALISTIC_COMMENTS.get(random.nextInt(REALISTIC_COMMENTS.size())));
                    comment.setLikeCount(random.nextInt(50));
                    comment.setStatus(1);
                    comment.setCreateTime(LocalDateTime.now().minusHours(random.nextInt(72)));
                    comment.setUpdateTime(LocalDateTime.now());

                    commentMapper.insert(comment);
                    totalComments++;
                    newsCommentCount.put(news.getId(), newsCommentCount.get(news.getId()) + 1);

                    int replyCount = random.nextInt(4);
                    for (int j = 0; j < replyCount; j++) {
                        Comment reply = new Comment();
                        reply.setNewsId(news.getId());
                        reply.setUserId(userList.get(random.nextInt(userList.size())).getId());
                        reply.setParentId(comment.getId());
                        reply.setContent(REPLY_COMMENTS.get(random.nextInt(REPLY_COMMENTS.size())));
                        reply.setLikeCount(random.nextInt(20));
                        reply.setStatus(1);
                        reply.setCreateTime(LocalDateTime.now().minusHours(random.nextInt(48)));
                        reply.setUpdateTime(LocalDateTime.now());

                        commentMapper.insert(reply);
                        totalComments++;
                        newsCommentCount.put(news.getId(), newsCommentCount.get(news.getId()) + 1);
                    }
                }
            }

            for (Map.Entry<Long, Integer> entry : newsCommentCount.entrySet()) {
                newsMapper.updateCommentCount(entry.getKey(), entry.getValue());
            }

            return Result.success("成功生成 " + totalComments + " 条评论数据");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("生成评论失败：" + e.getMessage());
        }
    }

    @PostMapping("/generate-shares")
    public Result<String> generateShares() {
        try {
            List<News> newsList = newsMapper.findAll();
            List<User> userList = userMapper.findAll();

            if (newsList.isEmpty() || userList.isEmpty()) {
                return Result.error("新闻或用户数据为空");
            }

            Map<Long, Integer> newsShareCount = new HashMap<>();
            int totalShares = 0;
            Random random = new Random();

            for (News news : newsList) {
                int shareCount = 10 + random.nextInt(40);
                newsShareCount.put(news.getId(), shareCount);

                for (int i = 0; i < shareCount; i++) {
                    userBehaviorMapper.insertUserBehavior(
                            userList.get(random.nextInt(userList.size())).getId(),
                            news.getId(),
                            5,
                            0
                    );
                    totalShares++;
                }
            }

            for (Map.Entry<Long, Integer> entry : newsShareCount.entrySet()) {
                newsMapper.updateShareCount(entry.getKey(), entry.getValue());
            }

            return Result.success("成功生成 " + totalShares + " 条转发数据");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("生成转发数据失败：" + e.getMessage());
        }
    }

    @PostMapping("/recalculate-hot-scores")
    public Result<String> recalculateHotScores() {
        try {
            List<News> newsList = newsMapper.findAll();
            int updatedCount = 0;

            for (News news : newsList) {
                recommendService.updateHotScore(news.getId());
                updatedCount++;
            }

            recommendService.refreshHotNewsCache();

            return Result.success("成功重新计算并更新 " + updatedCount + " 条新闻的热度分数");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("重新计算热度分数失败：" + e.getMessage());
        }
    }

    @PostMapping("/update-all-data")
    public Result<String> updateAllData() {
        try {
            StringBuilder result = new StringBuilder();

            result.append("开始更新所有数据...\n");

            result.append("1. 生成真实评论数据...\n");
            String commentResult = generateComments().getData();
            result.append(commentResult).append("\n");

            result.append("2. 生成转发数据...\n");
            String shareResult = generateShares().getData();
            result.append(shareResult).append("\n");

            result.append("3. 重新计算热度分数...\n");
            String hotScoreResult = recalculateHotScores().getData();
            result.append(hotScoreResult).append("\n");

            result.append("所有数据更新完成！");

            return Result.success(result.toString());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新所有数据失败：" + e.getMessage());
        }
    }

    @GetMapping("/data-summary")
    public Result<Map<String, Object>> getDataSummary() {
        try {
            Map<String, Object> summary = new HashMap<>();

            List<News> newsList = newsMapper.findAll();
            List<User> userList = userMapper.findAll();

            int totalNews = newsList.size();
            int totalUsers = userList.size();
            int totalComments = 0;
            int totalViews = 0;
            int totalLikes = 0;
            int totalShares = 0;
            int totalCollects = 0;

            for (News news : newsList) {
                totalComments += news.getCommentCount() != null ? news.getCommentCount() : 0;
                totalViews += news.getViewCount() != null ? news.getViewCount() : 0;
                totalLikes += news.getLikeCount() != null ? news.getLikeCount() : 0;
                totalShares += news.getShareCount() != null ? news.getShareCount() : 0;
                totalCollects += news.getCollectCount() != null ? news.getCollectCount() : 0;
            }

            summary.put("totalNews", totalNews);
            summary.put("totalUsers", totalUsers);
            summary.put("totalComments", totalComments);
            summary.put("totalViews", totalViews);
            summary.put("totalLikes", totalLikes);
            summary.put("totalShares", totalShares);
            summary.put("totalCollects", totalCollects);

            List<Map<String, Object>> newsDetails = new ArrayList<>();
            for (News news : newsList) {
                Map<String, Object> detail = new HashMap<>();
                detail.put("id", news.getId());
                detail.put("title", news.getTitle());
                detail.put("viewCount", news.getViewCount());
                detail.put("likeCount", news.getLikeCount());
                detail.put("commentCount", news.getCommentCount());
                detail.put("shareCount", news.getShareCount());
                detail.put("collectCount", news.getCollectCount());
                detail.put("hotScore", news.getHotScore());
                newsDetails.add(detail);
            }
            summary.put("newsDetails", newsDetails);

            return Result.success(summary);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取数据摘要失败：" + e.getMessage());
        }
    }
}
