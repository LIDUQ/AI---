package com.example.fund.notification.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationRecordResponse {

    private Long id;
    private String type;
    private String title;
    private String content;
    private LocalDateTime createdAt;
}
