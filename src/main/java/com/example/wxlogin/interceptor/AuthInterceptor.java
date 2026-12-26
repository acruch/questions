package com.example.wxlogin.interceptor;

import com.example.wxlogin.common.BizException;
import com.example.wxlogin.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录态校验拦截器：从 Authorization: Bearer &lt;token&gt; 解析 JWT，
 * 解析通过后把 userId / openid 放入 request 属性，供 Controller 使用。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 放行预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            throw new BizException(401, "未登录或缺少登录凭证");
        }

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();
        try {
            Claims claims = jwtUtil.parse(token);
            request.setAttribute("userId", Long.valueOf(claims.getSubject()));
            request.setAttribute("openid", claims.get("openid", String.class));
            return true;
        } catch (Exception e) {
            throw new BizException(401, "登录凭证无效或已过期，请重新登录");
        }
    }
}
