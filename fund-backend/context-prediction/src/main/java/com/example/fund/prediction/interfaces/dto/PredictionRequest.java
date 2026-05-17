package com.example.fund.prediction.interfaces.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PredictionRequest {

    @NotBlank
    private String fundCode;

    @NotBlank
    private String method; // linearRegression / movingAverage

    @Min(1)
    private int horizonDays;
}
