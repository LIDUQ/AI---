package com.example.fund.account.interfaces;

import com.example.fund.account.application.AuthAppService;
import com.example.fund.account.interfaces.dto.AuthResponse;
import com.example.fund.account.interfaces.dto.LoginRequest;
import com.example.fund.account.interfaces.dto.RegisterRequest;
import com.example.fund.shared.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：提供登录与注册，返回 JWT Token。
 */
@RestController
@RequestMapping("/api/v1/account/auth")
public class AuthController {

    private final AuthAppService authAppService;

    public AuthController(AuthAppService authAppService) {
        this.authAppService = authAppService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@RequestBody @Valid RegisterRequest request) {
        AuthAppService.AuthResult result = authAppService.register(request.getUsername(), request.getPassword(), request.getDisplayName());
        AuthResponse resp = new AuthResponse();
        resp.setUserId(result.userId());
        resp.setUsername(result.username());
        resp.setDisplayName(result.displayName());
        resp.setToken(result.token());
        return ApiResponse.success(resp);
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@RequestBody @Valid LoginRequest request) {
        AuthAppService.AuthResult result = authAppService.login(request.getUsername(), request.getPassword());
        AuthResponse resp = new AuthResponse();
        resp.setUserId(result.userId());
        resp.setUsername(result.username());
        resp.setDisplayName(result.displayName());
        resp.setToken(result.token());
        return ApiResponse.success(resp);
    }
}
