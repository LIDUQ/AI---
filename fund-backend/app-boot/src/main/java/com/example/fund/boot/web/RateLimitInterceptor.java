package com.example.fund.boot.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单令牌桶限流拦截器（占位版）。
 * 当前实现仅做粗粒度统计与日志输出，不真正拒绝请求，作为后续引入专业限流组件的预留点。
 */
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RateLimitInterceptor.class);

    private final Map<String, Instant> lastRequestTime = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String key = request.getRemoteAddr() + ":" + request.getRequestURI();
        Instant now = Instant.now();
        Instant last = lastRequestTime.put(key, now);
        if (last != null) {
            long diffMs = now.toEpochMilli() - last.toEpochMilli();
            if (diffMs < 50) {
                log.debug("RateLimit trace: addr={} uri={} interval={}ms", request.getRemoteAddr(), request.getRequestURI(), diffMs);
            }
        }
        // TODO: 未来可根据 diffMs 与阈值实现真正的令牌桶限流
        return true;
    }
}
