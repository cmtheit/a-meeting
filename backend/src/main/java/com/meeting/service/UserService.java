package com.meeting.service;

import com.meeting.entity.User;

public interface UserService {
    
    /**
     * 根据用户名查询用户
     */
    User findByUsername(String username);
    
    /**
     * 注册用户
     */
    boolean register(User user);
    
    /**
     * 根据ID查询用户
     */
    User findById(Long id);
}

