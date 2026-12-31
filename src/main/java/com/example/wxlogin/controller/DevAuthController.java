package com.example.wxlogin.controller;

import com.example.wxlogin.common.BizException;
import com.example.wxlogin.common.Result;
import com.example.wxlogin.dto.LoginResponse;
import com.example.wxlogin.entity.User;
import com.example.wxlogin.service.UserService;
import com.example.wxlogin.util.JwtUtil;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 本地开发专用免扫码登录（只在 dev Profile 注册，生产环境不存在该接口）。
 *
 * 存在意义：管理端（/api/admin/**）需要 ADMIN 角色才能调试，而真实管理员身份
 * 依赖微信 openid；本地没有云托管网关注入的 X-WX-OPENID，也无法扫码拿 code。
 * dev 模式下允许直接指定一个 openid 换取 token，角色仍由 WX_ADMIN_OPENIDS 白名单决定。
 *
 * 请求：POST /api/auth/dev-login  {"openid":"dev-admin"}
 */
@RestController
@RequestMapping("/api/auth")
@Profile("dev")
public class DevAuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public DevAuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/dev-login")
    public Result<LoginResponse> devLogin(@RequestBody(required = false) Map<String, String> body) {
        String openid = body == null ? null : body.get("openid");
        if (openid == null || openid.trim().isEmpty()) {
            throw new BizException(400, "openid 不能为空，例如 {\"openid\":\"dev-admin\"}");
        }
        User user = userService.loginByOpenid(openid.trim(), null);
        String token = jwtUtil.createToken(user.getId(), user.getOpenid());
        return Result.ok(new LoginResponse(token, user));
    }
}
