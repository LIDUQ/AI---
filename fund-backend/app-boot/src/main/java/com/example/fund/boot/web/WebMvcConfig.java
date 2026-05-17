package com.example.fund.boot.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：注册幂等与限流拦截器（占位实现）。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new IdempotencyInterceptor())
                .addPathPatterns("/api/v1/**");
        registry.addInterceptor(new RateLimitInterceptor())
                .addPathPatterns("/api/v1/**");
    }
}
