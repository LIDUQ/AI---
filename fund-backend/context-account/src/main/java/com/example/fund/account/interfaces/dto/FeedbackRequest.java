package com.example.fund.account.interfaces.dto;

import lombok.Data;

import java.util.List;

@Data
public class FeedbackRequest {

    private String content;
    private List<String> imageUrls;
}
