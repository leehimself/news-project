package com.news.recommend.service.impl;

import com.news.recommend.mapper.AdminMapper;
import com.news.recommend.pojo.Admin;
import com.news.recommend.service.AdminService;
import com.news.recommend.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Admin findById(Long id) {
        return adminMapper.findById(id);
    }

    @Override
    public Admin findByUsername(String username) {
        return adminMapper.findByUsername(username);
    }

    @Override
    @Transactional
    public Admin login(String username, String password, String ip) {
        Admin admin = adminMapper.findByUsername(username);
        if (admin == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (!jwtUtil.checkPassword(password, admin.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (admin.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }
        adminMapper.updateLastLogin(admin.getId(), LocalDateTime.now(), ip);
        return admin;
    }

    @Override
    @Transactional
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        Admin admin = adminMapper.findById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        if (!jwtUtil.checkPassword(oldPassword, admin.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        String newHash = jwtUtil.encryptPassword(newPassword);
        adminMapper.updatePassword(id, newHash);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        adminMapper.updateStatus(id, status);
    }
}
