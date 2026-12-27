package com.example.wxlogin.common;

import com.example.wxlogin.entity.User;
import com.example.wxlogin.mapper.UserMapper;
import org.springframework.stereotype.Component;

/**
 * 管理员权限校验：用于 /api/admin/** 接口。
 * 登录态由 AuthInterceptor 保证，这里再校验角色是否为 ADMIN。
 */
@Component
public class AdminGuard {

    private final UserMapper userMapper;

    public AdminGuard(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User require(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(401, "用户不存在或登录已失效");
        }
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new BizException(403, "需要管理员权限");
        }
        return user;
    }
}
