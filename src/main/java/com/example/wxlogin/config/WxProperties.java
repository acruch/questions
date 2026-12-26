package com.example.wxlogin.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信小程序配置（对应 application.yml 中 wx.miniprogram）。
 */
@Component
@ConfigurationProperties(prefix = "wx.miniprogram")
public class WxProperties {

    /** 小程序 AppID */
    private String appid;

    /** 小程序 AppSecret（仅允许保存在服务端） */
    private String secret;

    /** code2Session 接口地址 */
    private String code2sessionUrl;

    public String getAppid() {
        return appid;
    }

    public void setAppid(String appid) {
        this.appid = appid;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getCode2sessionUrl() {
        return code2sessionUrl;
    }

    public void setCode2sessionUrl(String code2sessionUrl) {
        this.code2sessionUrl = code2sessionUrl;
    }
}
