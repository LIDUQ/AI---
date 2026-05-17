package com.example.fund.account.interfaces.dto;

import lombok.Data;

@Data
public class UserProfileResponse {

    private Long id;
    private String username;
    private String nickname;
    private String phoneMasked;
}
