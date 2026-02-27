-- 管理员表迁移脚本
-- 在现有数据库中添加管理员表
-- 执行方式: mysql -u root -p news_recommend < migration_add_admin.sql

USE news_recommend;

-- 创建管理员表
CREATE TABLE IF NOT EXISTS `admin` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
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

-- 注意：管理员账号会在应用启动时自动初始化
-- 默认账号: admin / admin123

-- 清理旧的多余管理员账号（可选）
-- DELETE FROM `admin` WHERE username = 'superadmin';

-- 查看现有管理员
SELECT id, username, real_name, role, status, create_time FROM `admin`;
