package com.example.wxlogin.controller;

import com.example.wxlogin.common.BizException;
import com.example.wxlogin.common.Result;
import com.example.wxlogin.dto.LoginRequest;
import com.example.wxlogin.dto.LoginResponse;
import com.example.wxlogin.entity.User;
import com.example.wxlogin.service.UserService;
import com.example.wxlogin.util.JwtUtil;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 登录相关接口（无需 token）。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 传统小程序登录：用 wx.login 的 code 调 code2Session 换 openid。
     * 请求体：{"code": "..."}
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.loginByCode(request.getCode());
        String token = jwtUtil.createToken(user.getId(), user.getOpenid());
        return Result.ok(new LoginResponse(token, user));
    }

    /**
     * 微信云托管免登接口。
     * 仅当小程序通过 wx.cloud.callContainer 访问本服务时，
     * 云托管网关才会注入 X-WX-OPENID / X-WX-UNIONID 请求头。
     *
     * 安全提示：该身份头由云托管网关在官方链路中注入；若服务同时暴露了可被公网直接
     * 访问的地址，应在云托管控制台收紧访问来源，或改用 /api/auth/login 的 code 校验。
     */
    @PostMapping("/cloud")
    public Result<LoginResponse> cloudLogin(
            @RequestHeader(value = "X-WX-OPENID", required = false) String openid,
            @RequestHeader(value = "X-WX-UNIONID", required = false) String unionid) {

        if (openid == null || openid.trim().isEmpty()) {
            throw new BizException(401,
                    "未获取到 X-WX-OPENID，请确认通过 wx.cloud.callContainer 访问且已开通云托管免鉴权");
        }

        User user = userService.loginByOpenid(openid.trim(), unionid);
        String token = jwtUtil.createToken(user.getId(), user.getOpenid());
        return Result.ok(new LoginResponse(token, user));
    }
}
