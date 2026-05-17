package com.example.fund.portfolio.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OcrHoldingCandidateResponse {

    private String fundCode;
    private String fundName;
    private BigDecimal shares;
    private BigDecimal purchaseAmount;
    private double confidence;
}
