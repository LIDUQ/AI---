package com.example.fund.boot.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 幂等键拦截器：预留基于 Header Idempotency-Key 的幂等控制入口。
 * 当前实现仅记录日志，不做真正拦截，便于后续扩展为 Redis/数据库去重。
 */
public class IdempotencyInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(IdempotencyInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String key = request.getHeader("Idempotency-Key");
        if (key != null && !key.isBlank()) {
            log.debug("Idempotency-Key received: {} {} key={} ", request.getMethod(), request.getRequestURI(), key);
            // TODO: 可在此处接入 Redis/DB 进行去重控制
        }
        return true;
    }
}
