package com.news.recommend.service;

import com.news.recommend.pojo.Admin;

public interface AdminService {
    
    Admin findById(Long id);
    
    Admin findByUsername(String username);
    
    Admin login(String username, String password, String ip);
    
    void updatePassword(Long id, String oldPassword, String newPassword);
    
    void updateStatus(Long id, Integer status);
}
