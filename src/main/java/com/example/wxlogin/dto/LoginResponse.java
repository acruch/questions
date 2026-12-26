package com.example.wxlogin.dto;

import com.example.wxlogin.entity.User;

/**
 * 登录成功响应：自定义登录态 token + 用户信息。
 */
public class LoginResponse {

    /** 业务自定义登录态（JWT），小程序后续请求放在 Authorization 头 */
    private String token;

    private User userInfo;

    public LoginResponse() {
    }

    public LoginResponse(String token, User userInfo) {
        this.token = token;
        this.userInfo = userInfo;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public User getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(User userInfo) {
        this.userInfo = userInfo;
    }
}
