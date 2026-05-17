package com.example.fund.portfolio.domain.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OcrHoldingCandidate {

    private String fundCode;
    private String fundName;
    private BigDecimal shares;
    private BigDecimal purchaseAmount;
    private double confidence;
}
