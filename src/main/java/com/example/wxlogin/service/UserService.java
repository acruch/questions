package com.example.wxlogin.service;

import com.example.wxlogin.common.BizException;
import com.example.wxlogin.dto.UpdateProfileRequest;
import com.example.wxlogin.dto.WxCode2SessionResponse;
import com.example.wxlogin.entity.User;
import com.example.wxlogin.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 用户登录与资料业务。
 */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final WxApiService wxApiService;

    /**
     * 管理员 openid 白名单，来自配置 wx.admin.openids / 环境变量 WX_ADMIN_OPENIDS。
     */
    @Value("${wx.admin.openids:}")
    private String adminOpenids;

    public UserService(UserMapper userMapper, WxApiService wxApiService) {
        this.userMapper = userMapper;
        this.wxApiService = wxApiService;
    }

    /**
     * 小程序登录：
     * 1. 用 code 调微信换取 openid / session_key；
     * 2. 按 openid 查询用户，不存在则注册，存在则更新登录信息；
     * 3. 返回用户实体（session_key 不会序列化给前端）。
     */
    @Transactional(rollbackFor = Exception.class)
    public User loginByCode(String code) {
        WxCode2SessionResponse session = wxApiService.code2Session(code);

        LocalDateTime now = LocalDateTime.now();
        User user = userMapper.findByOpenid(session.getOpenid());

        if (user == null) {
            user = new User();
            user.setOpenid(session.getOpenid());
            user.setUnionid(session.getUnionid());
            // 生产环境建议对 sessionKey 做对称加密后再入库
            user.setSessionKey(session.getSessionKey());
            user.setLastLoginAt(now);
            user.setCreatedAt(now);
            user.setUpdatedAt(now);
            userMapper.insert(user);
        } else {
            user.setUnionid(session.getUnionid());
            user.setSessionKey(session.getSessionKey());
            user.setLastLoginAt(now);
            user.setUpdatedAt(now);
            userMapper.updateLoginInfo(user);
        }

        applyAdminRole(user);
        return user;
    }

    /**
     * 微信云托管免登：小程序经 wx.cloud.callContainer 访问时，
     * 网关会注入可信的 X-WX-OPENID / X-WX-UNIONID，无需 code 与 session_key。
     * 按 openid 查/建用户并更新登录时间；已存在用户保留原 session_key 与 unionid。
     */
    @Transactional(rollbackFor = Exception.class)
    public User loginByOpenid(String openid, String unionid) {
        LocalDateTime now = LocalDateTime.now();
        User user = userMapper.findByOpenid(openid);

        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setUnionid(unionid);
            user.setLastLoginAt(now);
            user.setCreatedAt(now);
            user.setUpdatedAt(now);
            userMapper.insert(user);
        } else {
            if (unionid != null && !unionid.isEmpty()) {
                user.setUnionid(unionid);
            }
            // user 由数据库查出，sessionKey 为原值，updateLoginInfo 会原样写回，不会被清空
            user.setLastLoginAt(now);
            user.setUpdatedAt(now);
            userMapper.updateLoginInfo(user);
        }

        applyAdminRole(user);
        return user;
    }

    /**
     * 命中管理员白名单的用户自动提升为 ADMIN（仅在角色变化时写库）。
     */
    private void applyAdminRole(User user) {
        if (user == null || user.getOpenid() == null) {
            return;
        }
        boolean inWhitelist = Arrays.stream(adminOpenids.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .anyMatch(openid -> openid.equals(user.getOpenid()));
        if (inWhitelist && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            userMapper.updateRole(user.getId(), "ADMIN");
            user.setRole("ADMIN");
        }
    }

    public User getById(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        return user;
    }

    /**
     * 更新昵称/头像（仅更新请求中非空的字段）。
     */
    @Transactional(rollbackFor = Exception.class)
    public User updateProfile(Long userId, UpdateProfileRequest request) {
        User user = getById(userId);

        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.updateProfile(user);
        return user;
    }
}
