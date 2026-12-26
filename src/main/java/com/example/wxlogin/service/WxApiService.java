package com.example.wxlogin.service;

import com.example.wxlogin.common.BizException;
import com.example.wxlogin.config.WxProperties;
import com.example.wxlogin.dto.WxCode2SessionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * 封装微信服务端接口调用。
 * 注意：code2Session 只能在开发者服务器调用，AppSecret 不能进入小程序。
 */
@Service
public class WxApiService {

    private static final Logger log = LoggerFactory.getLogger(WxApiService.class);

    /** 固定参数 grant_type */
    private static final String GRANT_TYPE = "authorization_code";

    private final RestTemplate restTemplate;
    private final WxProperties wxProperties;

    public WxApiService(RestTemplate restTemplate, WxProperties wxProperties) {
        this.restTemplate = restTemplate;
        this.wxProperties = wxProperties;
    }

    /**
     * 用小程序登录 code 换取 openid / session_key / unionid。
     *
     * @param code wx.login() 返回的临时凭证，5 分钟内有效且只能使用一次
     */
    public WxCode2SessionResponse code2Session(String code) {
        // 使用 URI 模板占位，避免参数拼接和编码问题
        String url = wxProperties.getCode2sessionUrl()
                + "?appid={appid}&secret={secret}&js_code={jsCode}&grant_type={grantType}";

        WxCode2SessionResponse response;
        try {
            response = restTemplate.getForObject(
                    url,
                    WxCode2SessionResponse.class,
                    wxProperties.getAppid(),
                    wxProperties.getSecret(),
                    code,
                    GRANT_TYPE);
        } catch (RestClientException e) {
            log.error("调用微信 code2Session 网络异常", e);
            throw new BizException(502, "调用微信登录接口失败：" + e.getMessage());
        }

        if (response == null) {
            throw new BizException(502, "微信登录接口返回为空");
        }

        // 微信失败时会返回非 0 的 errcode（成功时不返回该字段）
        if (response.getErrcode() != null && response.getErrcode() != 0) {
            log.warn("code2Session 失败: errcode={}, errmsg={}", response.getErrcode(), response.getErrmsg());
            throw new BizException(401,
                    "微信登录失败(" + response.getErrcode() + ")：" + response.getErrmsg());
        }

        if (response.getOpenid() == null || response.getOpenid().isEmpty()) {
            throw new BizException(502, "微信登录接口未返回 openid");
        }

        return response;
    }
}
