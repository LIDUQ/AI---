package com.example.fund.account.application;

import com.example.fund.account.domain.model.User;
import com.example.fund.account.domain.repository.UserRepository;
import com.example.fund.shared.error.BusinessException;
import com.example.fund.shared.error.ErrorCode;
import com.example.fund.shared.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 认证应用服务：负责登录/注册与 JWT 生成。
 */
@Service
public class AuthAppService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthAppService(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResult register(String username, String rawPassword, String displayName) {
        userRepository.findByUsername(username).ifPresent(u -> {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR.getCode(), "用户名已存在");
        });
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setDisplayName(displayName);
        user = userRepository.save(user);
        String token = jwtTokenProvider.generateToken(user.getUsername(), Map.of("uid", user.getId()));
        return new AuthResult(user.getId(), user.getUsername(), user.getDisplayName(), token);
    }

    public AuthResult login(String username, String rawPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "用户不存在"));
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "用户名或密码错误");
        }
        String token = jwtTokenProvider.generateToken(user.getUsername(), Map.of("uid", user.getId()));
        return new AuthResult(user.getId(), user.getUsername(), user.getDisplayName(), token);
    }

    public record AuthResult(Long userId, String username, String displayName, String token) {
    }
}
