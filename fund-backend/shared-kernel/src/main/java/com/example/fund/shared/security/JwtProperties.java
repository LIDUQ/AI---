package com.example.fund.shared.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性，从 fund.security.jwt 前缀读取。
 */
@Data
@Component
@ConfigurationProperties(prefix = "fund.security.jwt")
public class JwtProperties {

    /**
     * 签名密钥，建议在生产环境通过环境变量覆盖。
     */
    private String secret;

    /**
     * 过期时间（小时）。
     */
    private long expirationHours = 24L;
}
