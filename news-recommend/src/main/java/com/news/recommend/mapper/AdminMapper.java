package com.news.recommend.mapper;

import com.news.recommend.pojo.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

@Mapper
public interface AdminMapper {
    
    Admin findByUsername(@Param("username") String username);
    
    Admin findById(@Param("id") Long id);
    
    void insert(Admin admin);
    
    void updateLastLogin(@Param("id") Long id, @Param("lastLoginTime") LocalDateTime lastLoginTime, @Param("lastLoginIp") String lastLoginIp);
    
    void updatePassword(@Param("id") Long id, @Param("password") String password);
    
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
