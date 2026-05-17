-- 创建数据库
CREATE DATABASE IF NOT EXISTS news_recommend DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE news_recommend;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 新闻分类表
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `description` VARCHAR(255) COMMENT '分类描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新闻分类表';

-- 新闻表
CREATE TABLE IF NOT EXISTS `news` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '新闻ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `summary` VARCHAR(500) COMMENT '摘要',
    `cover_image` VARCHAR(255) COMMENT '封面图片',
    `source_url` VARCHAR(500) COMMENT '原文链接',
    `category_id` BIGINT COMMENT '分类ID',
    `author_id` BIGINT COMMENT '作者ID',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `comment_count` INT DEFAULT 0 COMMENT '评论数',
    `collect_count` INT DEFAULT 0 COMMENT '收藏数',
    `share_count` INT DEFAULT 0 COMMENT '分享数',
    `hot_score` DOUBLE DEFAULT 0 COMMENT '热度分数',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-已发布，0-草稿',
    `publish_time` DATETIME COMMENT '发布时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_category_id` (`category_id`),
    INDEX `idx_author_id` (`author_id`),
    INDEX `idx_hot_score` (`hot_score`),
    INDEX `idx_publish_time` (`publish_time`),
    INDEX `idx_status` (`status`),
    INDEX `idx_status_hot_score` (`status`, `hot_score`),
    INDEX `idx_category_status_time` (`category_id`, `status`, `publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新闻表';

-- 用户行为表
CREATE TABLE IF NOT EXISTS `user_behavior` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '行为ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `news_id` BIGINT NOT NULL COMMENT '新闻ID',
    `behavior_type` TINYINT NOT NULL COMMENT '行为类型：1-浏览，2-点赞，3-评论，4-收藏，5-分享',
    `duration` INT DEFAULT 0 COMMENT '浏览时长(秒)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_news_id` (`news_id`),
    INDEX `idx_behavior_type` (`behavior_type`),
    INDEX `idx_user_behavior_time` (`user_id`, `behavior_type`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户行为表';

-- 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `news_id` BIGINT NOT NULL COMMENT '新闻ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    UNIQUE KEY `uk_user_news` (`user_id`, `news_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_news_id` (`news_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    `news_id` BIGINT NOT NULL COMMENT '新闻ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID（回复时使用）',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_news_id` (`news_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_parent_id` (`parent_id`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_news_status_parent_time` (`news_id`, `status`, `parent_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 评论点赞表
CREATE TABLE IF NOT EXISTS `comment_like` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '点赞ID',
    `comment_id` BIGINT NOT NULL COMMENT '评论ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`),
    INDEX `idx_comment_id` (`comment_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论点赞表';

-- 管理员表
CREATE TABLE IF NOT EXISTS `admin` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `phone` VARCHAR(20) COMMENT '联系电话',
    `email` VARCHAR(100) COMMENT '邮箱',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `role` TINYINT DEFAULT 1 COMMENT '角色：1-管理员',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_username` (`username`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 插入测试数据 - 分类
INSERT IGNORE INTO `category` (`name`, `description`, `sort`) VALUES
('科技', '科技新闻资讯', 1),
('财经', '财经新闻资讯', 2),
('体育', '体育新闻资讯', 3),
('娱乐', '娱乐新闻资讯', 4),
('国际', '国际新闻资讯', 5);

-- 插入测试数据 - 用户 (密码由应用启动时BCrypt加密，此处为占位)
INSERT IGNORE INTO `user` (`username`, `password`, `nickname`, `email`, `phone`) VALUES
('admin', 'IGNORE_LEGACY_MD5_MIGRATION', '管理员', 'admin@example.com', '13800138000'),
('user1', 'IGNORE_LEGACY_MD5_MIGRATION', '用户1', 'user1@example.com', '13800138001'),
('user2', 'IGNORE_LEGACY_MD5_MIGRATION', '用户2', 'user2@example.com', '13800138002');

-- 插入测试数据 - 新闻
INSERT IGNORE INTO `news` (`title`, `content`, `summary`, `cover_image`, `source_url`, `category_id`, `author_id`, `view_count`, `like_count`, `comment_count`, `collect_count`, `share_count`, `hot_score`, `status`, `publish_time`) VALUES
('人工智能技术突破：GPT-5即将发布', '人工智能领域迎来重大突破，OpenAI宣布GPT-5即将发布，这将彻底改变人机交互方式...', 'AI技术重大突破，GPT-5即将震撼发布', NULL, NULL, 1, 1, 15000, 800, 200, 500, 300, 0.0, 1, NOW()),
('2024年全球经济增长预期上调', '国际货币基金组织发布最新报告，上调2024年全球经济增长预期至3.2%...', 'IMF上调全球经济增长预期', NULL, NULL, 2, 1, 12000, 600, 150, 400, 250, 0.0, 1, NOW()),
('世界杯预选赛：中国队3-0大胜', '在昨晚进行的世界杯预选赛中，中国队以3-0大胜对手，晋级形势大好...', '国足世预赛大胜，晋级在望', NULL, NULL, 3, 2, 20000, 1200, 400, 600, 500, 0.0, 1, NOW()),
('年度最佳电影榜单揭晓', '2024年度最佳电影榜单正式揭晓，多部国产电影入选...', '2024年度最佳电影榜单出炉', NULL, NULL, 4, 2, 18000, 900, 300, 550, 400, 0.0, 1, NOW()),
('国际局势新变化：多国领导人会晤', '多国领导人在联合国总部举行会晤，就全球性问题进行深入讨论...', '多国领导人举行重要会晤', NULL, NULL, 5, 1, 10000, 500, 100, 300, 200, 0.0, 1, NOW()),
('量子计算取得重大进展', '科学家在量子计算领域取得重大突破，实现了更稳定的量子比特...', '量子计算研究取得突破性进展', NULL, NULL, 1, 1, 8000, 400, 80, 250, 150, 0.0, 1, NOW()),
('新能源汽车销量创新高', '2024年新能源汽车销量突破千万辆，市场渗透率超过40%...', '新能源汽车市场持续火热', NULL, NULL, 2, 2, 14000, 700, 180, 450, 350, 0.0, 1, NOW()),
('NBA季后赛：湖人队晋级决赛', 'NBA季后赛激战正酣，湖人队成功晋级总决赛...', '湖人队晋级NBA总决赛', NULL, NULL, 3, 2, 25000, 1500, 500, 700, 600, 0.0, 1, NOW()),
('热门综艺节目收视率破纪录', '最新一期热门综艺节目收视率突破历史记录，引发全民热议...', '热门综艺收视率创新高', NULL, NULL, 4, 2, 16000, 850, 280, 480, 380, 0.0, 1, NOW()),
('气候变化大会达成新协议', '联合国气候变化大会达成重要协议，各国承诺加大减排力度...', '气候大会达成重要协议', NULL, NULL, 5, 1, 9000, 450, 120, 280, 180, 0.0, 1, NOW());

-- 插入测试数据 - 用户行为
INSERT IGNORE INTO `user_behavior` (`user_id`, `news_id`, `behavior_type`, `duration`) VALUES
(2, 1, 1, 120),
(2, 1, 2, 0),
(2, 1, 4, 0),
(2, 3, 1, 180),
(2, 3, 2, 0),
(2, 3, 3, 0),
(2, 8, 1, 300),
(2, 8, 2, 0),
(2, 8, 5, 0),
(3, 2, 1, 150),
(3, 2, 2, 0),
(3, 4, 1, 200),
(3, 4, 2, 0),
(3, 4, 4, 0),
(3, 7, 1, 100),
(3, 9, 1, 250),
(3, 9, 2, 0);

-- RSS订阅源表
CREATE TABLE IF NOT EXISTS `rss_feed` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订阅源ID',
    `name` VARCHAR(100) NOT NULL COMMENT '订阅源名称',
    `url` VARCHAR(500) NOT NULL COMMENT 'RSS源URL',
    `category_id` BIGINT COMMENT '默认分类ID',
    `status` TINYINT DEFAULT 1 COMMENT '1-启用 0-停用',
    `fetch_interval` INT DEFAULT 30 COMMENT '抓取间隔(分钟)',
    `last_fetch_time` DATETIME COMMENT '上次抓取时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RSS订阅源表';

-- 预置RSS源
INSERT IGNORE INTO `rss_feed` (`name`, `url`, `category_id`, `status`, `fetch_interval`) VALUES
('新闻联播', 'https://rss.injahow.cn/cctv/news', 5, 1, 30);
