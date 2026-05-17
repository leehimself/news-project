package com.news.recommend.config;

import com.news.recommend.mapper.UserMapper;
import com.news.recommend.pojo.User;
import com.news.recommend.utils.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Order(1)
public class UserInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(UserInitializer.class);
    private static final String PLACEHOLDER = "IGNORE_LEGACY_MD5_MIGRATION";

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void run(String... args) {
        initDefaultUsers();
    }

    private void initDefaultUsers() {
        try {
            initUser("user1", "123456", "用户1");
            initUser("user2", "123456", "用户2");
            initUser("user3", "123456", "用户3");
            logger.info("默认用户账号初始化完成");
        } catch (Exception e) {
            logger.warn("用户表可能不存在，请先执行数据库迁移脚本: {}", e.getMessage());
        }
    }

    private void initUser(String username, String password, String nickname) {
        User user = userMapper.findByUsername(username);
        String encryptedPassword = jwtUtil.encryptPassword(password);

        if (user == null) {
            user = new User();
            user.setUsername(username);
            user.setPassword(encryptedPassword);
            user.setNickname(nickname);
            user.setStatus(1);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userMapper.insert(user);
            logger.info("默认用户已创建 - 用户名: {}", username);
        } else if (PLACEHOLDER.equals(user.getPassword())) {
            userMapper.updatePassword(user.getId(), encryptedPassword);
            logger.info("用户密码已修复 - 用户名: {}", username);
        }
    }
}
