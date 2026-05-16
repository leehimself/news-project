package com.news.recommend.service.impl;

import com.news.recommend.mapper.UserMapper;
import com.news.recommend.pojo.User;
import com.news.recommend.service.UserService;
import com.news.recommend.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public List<User> findAll() {
        return userMapper.findAll();
    }

    @Override
    public User findById(Long id) {
        return userMapper.findById(id);
    }

    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    @Transactional
    public void register(User user) {
        user.setPassword(jwtUtil.encryptPassword(user.getPassword()));
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        try {
            userMapper.insert(user);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            throw new RuntimeException("用户名已存在");
        }
    }

    @Override
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (!jwtUtil.checkPassword(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }
        return user;
    }

    @Override
    @Transactional
    public void updateUserInfo(User user) {
        User existUser = userMapper.findById(user.getId());
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!jwtUtil.checkPassword(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        String newHash = jwtUtil.encryptPassword(newPassword);
        userMapper.updatePassword(id, newHash);
    }

    @Override
    @Transactional
    public void updateUsername(Long id, String newUsername) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        User existUser = userMapper.findByUsername(newUsername);
        if (existUser != null && !existUser.getId().equals(id)) {
            throw new RuntimeException("用户名已存在");
        }
        userMapper.updateUsername(id, newUsername);
    }

    @Override
    @Transactional
    public void updateAvatar(Long id, String avatarUrl) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        userMapper.updateAvatar(id, avatarUrl);
    }
}
