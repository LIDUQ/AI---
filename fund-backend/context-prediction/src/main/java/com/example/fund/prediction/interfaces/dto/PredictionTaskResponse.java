package com.example.fund.prediction.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PredictionTaskResponse {

    private Long id;
    private String fundCode;
    private String method;
    private int horizonDays;
    private String status;
    private String resultSummary;
    private LocalDateTime createdAt;
    private String riskWarning;
}
