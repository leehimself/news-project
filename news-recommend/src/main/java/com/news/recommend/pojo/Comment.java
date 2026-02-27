package com.news.recommend.pojo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Comment {
    private Long id;
    private Long newsId;
    private Long userId;
    private Long parentId;
    private String content;
    private Integer likeCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 关联信息
    private User user;
    private String nickname;
    private String avatar;
    
    // 子评论（回复）
    private List<Comment> replies;
    
    // 当前用户是否点赞
    private Boolean isLiked;
}
