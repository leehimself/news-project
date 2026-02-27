package com.news.recommend.config;

import com.news.recommend.mapper.AdminMapper;
import com.news.recommend.pojo.Admin;
import com.news.recommend.utils.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(AdminInitializer.class);

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void run(String... args) {
        initDefaultAdmin();
    }

    private void initDefaultAdmin() {
        try {
            String username = "admin";
            String password = "admin123";
            String realName = "管理员";
            String phone = "13800000001";
            String email = "admin@example.com";
            
            Admin existingAdmin = adminMapper.findByUsername(username);
            String encryptedPassword = jwtUtil.encryptPassword(password);
            
            if (existingAdmin == null) {
                Admin admin = new Admin();
                admin.setUsername(username);
                admin.setPassword(encryptedPassword);
                admin.setRealName(realName);
                admin.setPhone(phone);
                admin.setEmail(email);
                admin.setRole(1);
                admin.setStatus(1);
                admin.setCreateTime(LocalDateTime.now());
                admin.setUpdateTime(LocalDateTime.now());
                adminMapper.insert(admin);
                logger.info("创建管理员账号成功 - 用户名: {}, 密码: {}", username, password);
            } else {
                if (!encryptedPassword.equals(existingAdmin.getPassword())) {
                    adminMapper.updatePassword(existingAdmin.getId(), encryptedPassword);
                    logger.info("更新管理员密码 - 用户名: {}, 新密码: {}", username, password);
                } else {
                    logger.info("管理员账号已存在且密码正确 - 用户名: {}", username);
                }
            }
            
            logger.info("管理员账号初始化检查完成");
        } catch (Exception e) {
            logger.warn("管理员表可能不存在，请先执行数据库迁移脚本: {}", e.getMessage());
        }
    }
}
