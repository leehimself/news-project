package com.news.recommend.mapper;

import com.news.recommend.pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    
    List<User> findAll();
    
    User findById(@Param("id") Long id);
    
    User findByUsername(@Param("username") String username);
    
    void insert(User user);
    
    void update(User user);
    
    void deleteById(@Param("id") Long id);
    
    void updatePassword(@Param("id") Long id, @Param("password") String password);
    
    void updateUsername(@Param("id") Long id, @Param("username") String username);
    
    void updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);
}
