package com.example.fund.analytics.interfaces;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReportResponse {

    private Long id;
    private String type;
    private LocalDateTime generatedAt;
    private String summary;
    private String fileUrl;
}
