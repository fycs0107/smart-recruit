package com.fycs.smartrecruit.interceptor;

import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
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
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            throw new BizException(ApiErrorCode.UNAUTHORIZED, "Access denied: missing Authorization token.");
        }

        Long userId;
        try {
            userId = JwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            throw new BizException(ApiErrorCode.UNAUTHORIZED, "Access denied: invalid or expired token.");
        }

        String redisToken = redisTemplate.opsForValue().get("login_token:" + userId);
        if (redisToken == null || !redisToken.equals(token)) {
            throw new BizException(ApiErrorCode.UNAUTHORIZED, "Access denied: login expired or token replaced.");
        }
        request.setAttribute("currentUserId", userId);
        return true;
    }
}
