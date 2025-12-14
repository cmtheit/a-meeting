package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.entity.User;
import com.meeting.service.UserService;
import com.meeting.utils.JwtUtil;
import com.meeting.utils.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");

        if (username == null || username.isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            return Result.error("密码不能为空");
        }

        // 查询用户
        User user = userService.findByUsername(username);
        if (user == null) {
            return Result.error("用户名或密码错误");
        }

        // 验证密码
        if (!PasswordUtil.matches(password, user.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        // 生成 Token
        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        
        // 不返回密码
        User userInfo = new User();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRole(user.getRole());
        userInfo.setCreateTime(user.getCreateTime());
        result.put("user", userInfo);

        return Result.success("登录成功", result);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, String> registerForm) {
        String username = registerForm.get("username");
        String password = registerForm.get("password");
        String confirmPassword = registerForm.get("confirmPassword");

        // 验证输入
        if (username == null || username.isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (username.length() < 3) {
            return Result.error("用户名长度不能少于3位");
        }
        if (password == null || password.isEmpty()) {
            return Result.error("密码不能为空");
        }
        if (password.length() < 6) {
            return Result.error("密码长度不能少于6位");
        }
        if (!password.equals(confirmPassword)) {
            return Result.error("两次输入的密码不一致");
        }

        // 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole("user"); // 默认角色为普通用户

        // 注册
        boolean success = userService.register(user);
        if (!success) {
            return Result.error("用户名已存在");
        }

        return Result.success("注册成功", null);
    }

    /**
     * 用户退出
     */
    @PostMapping("/logout")
    public Result<?> logout() {
        // 简单实现，实际可以加入 Token 黑名单等逻辑
        return Result.success("退出成功", null);
    }
}

