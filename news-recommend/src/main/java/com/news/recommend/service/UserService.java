package com.news.recommend.service;

import com.news.recommend.pojo.User;

import java.util.List;

public interface UserService {

    List<User> findAll();

    User findById(Long id);

    User findByUsername(String username);

    void register(User user);

    User login(String username, String password);

    void updateUserInfo(User user);

    void deleteUser(Long id);

    void updatePassword(Long id, String oldPassword, String newPassword);

    void updateUsername(Long id, String newUsername);

    void updateAvatar(Long id, String avatarUrl);
}
