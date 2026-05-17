package com.example.fund.account.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class FeedbackResponse {

    private Long id;
    private String content;
    private List<String> imageUrls;
    private LocalDateTime createdAt;
    private String status;
}
