package com.example.wxlogin.dto;

import javax.validation.constraints.NotBlank;

/**
 * 登录请求：小程序 wx.login() 得到的临时 code。
 */
public class LoginRequest {

    @NotBlank(message = "code 不能为空")
    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
