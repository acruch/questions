package com.example.wxlogin.controller;

import com.example.wxlogin.common.Result;
import com.example.wxlogin.dto.UpdateProfileRequest;
import com.example.wxlogin.entity.User;
import com.example.wxlogin.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户信息接口（需要登录，由 AuthInterceptor 校验 JWT）。
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 获取当前登录用户信息。
     */
    @GetMapping("/profile")
    public Result<User> profile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(userService.getById(userId));
    }

    /**
     * 更新昵称/头像。
     */
    @PutMapping("/profile")
    public Result<User> updateProfile(HttpServletRequest request,
                                      @RequestBody UpdateProfileRequest body) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(userService.updateProfile(userId, body));
    }
}
