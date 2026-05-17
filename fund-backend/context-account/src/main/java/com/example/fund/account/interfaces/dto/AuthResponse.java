package com.example.fund.account.interfaces.dto;

import lombok.Data;

@Data
public class AuthResponse {

    private Long userId;
    private String username;
    private String displayName;
    private String token;
}
