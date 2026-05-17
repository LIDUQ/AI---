package com.example.fund.account.domain.model;

import lombok.Data;

/**
 * 用户基础信息（简化版）。
 */
@Data
public class UserProfile {

    private Long id;
    private String username;
    private String nickname;
    private String phoneMasked;
}
