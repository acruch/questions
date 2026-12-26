package com.example.wxlogin.dto;

/**
 * 更新昵称/头像请求（字段均可空，服务端只更新非空字段）。
 */
public class UpdateProfileRequest {

    private String nickname;

    private String avatarUrl;

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
}
