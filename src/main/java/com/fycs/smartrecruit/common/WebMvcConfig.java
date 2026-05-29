package com.fycs.smartrecruit.common;

import com.fycs.smartrecruit.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**") // 拦截绝大部分请求
                // 下面这些是白名单（不需要 Token 也能访问的接口）
                .excludePathPatterns(
                        "/sys/user/login", // 登录接口肯定不能拦
                        "/sys/user/register",
                        "/sys/user/test",  // 咱们之前写的测试接口放行一下
                        "/sys/user/error"
                );
    }
}