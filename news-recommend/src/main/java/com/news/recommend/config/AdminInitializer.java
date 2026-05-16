package com.news.recommend.config;

import com.news.recommend.mapper.AdminMapper;
import com.news.recommend.pojo.Admin;
import com.news.recommend.utils.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${admin.default-username:admin}")
    private String defaultUsername;

    @Value("${admin.default-password:admin123}")
    private String defaultPassword;

    @Override
    public void run(String... args) {
        initDefaultAdmin();
    }

    private void initDefaultAdmin() {
        try {
            String realName = "管理员";
            String phone = "13800000001";
            String email = "admin@example.com";

            Admin existingAdmin = adminMapper.findByUsername(defaultUsername);

            if (existingAdmin == null) {
                String encryptedPassword = jwtUtil.encryptPassword(defaultPassword);
                Admin admin = new Admin();
                admin.setUsername(defaultUsername);
                admin.setPassword(encryptedPassword);
                admin.setRealName(realName);
                admin.setPhone(phone);
                admin.setEmail(email);
                admin.setRole(1);
                admin.setStatus(1);
                admin.setCreateTime(LocalDateTime.now());
                admin.setUpdateTime(LocalDateTime.now());
                adminMapper.insert(admin);
                logger.info("默认管理员账号已创建 - 用户名: {}", defaultUsername);
                logger.warn("请立即修改默认管理员密码！");
            } else {
                logger.info("管理员账号已存在 - 用户名: {}", defaultUsername);
            }

            logger.info("管理员账号初始化检查完成");
        } catch (Exception e) {
            logger.warn("管理员表可能不存在，请先执行数据库迁移脚本: {}", e.getMessage());
        }
    }
}
