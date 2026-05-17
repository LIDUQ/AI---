package com.example.fund.notification.interfaces.dto;

import lombok.Data;

@Data
public class NotificationSettingUpdateRequest {

    private boolean netValueEnabled;
    private boolean thresholdEnabled;
    private boolean reportEnabled;
}
