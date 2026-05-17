package com.example.fund.account.interfaces.dto;

import lombok.Data;

@Data
public class UserPreferenceResponse {

    private String language;
    private String theme;
    private boolean notificationsEnabled;
}
