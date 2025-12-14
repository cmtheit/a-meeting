package com.meeting.service.impl;

import com.meeting.entity.User;
import com.meeting.mapper.UserMapper;
import com.meeting.service.UserService;
import com.meeting.utils.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User findByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(user.getUsername());
        if (existingUser != null) {
            return false;
        }
        
        // 加密密码
        user.setPassword(PasswordUtil.encode(user.getPassword()));
        
        // 设置默认角色为 user
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("user");
        }
        
        return userMapper.insert(user) > 0;
    }

    @Override
    public User findById(Long id) {
        return userMapper.selectById(id);
    }
}

