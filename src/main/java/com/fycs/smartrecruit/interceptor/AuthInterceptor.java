package com.fycs.smartrecruit.interceptor;

import com.fycs.smartrecruit.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 从请求头中获取 Token (前端通常会把 Token 放在 Header 的 Authorization 字段里)
        String token = request.getHeader("Authorization");

        // 2. 如果没带 Token，直接拦截打回
        if (token == null || token.isEmpty()) {
            throw new RuntimeException("访问被拒绝：未提供有效的身份令牌，请先登录！");
        }

        try {
            // 3. 尝试解析 Token
            Long userId = JwtUtil.getUserIdFromToken(token);

            // 4. 去 Redis 里查一下，这个 Token 是不是还在有效期内（防止用户被系统强制踢下线）
            String redisToken = redisTemplate.opsForValue().get("login_token:" + userId);
            if (redisToken == null || !redisToken.equals(token)) {
                throw new RuntimeException("访问被拒绝：登录已过期或在其他设备登录！");
            }

            // 5. 将解析出来的 userId 放到 request 里，方便后面的 Controller 直接取用
            request.setAttribute("currentUserId", userId);

            // 放行！
            return true;

        } catch (Exception e) {
            throw new RuntimeException("访问被拒绝：身份令牌无效或已过期！");
        }
    }
}