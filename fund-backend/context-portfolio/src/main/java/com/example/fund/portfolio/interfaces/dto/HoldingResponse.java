package com.example.fund.portfolio.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HoldingResponse {

    private Long id;
    private String fundCode;
    private String fundName;
    private BigDecimal shares;
    private BigDecimal currentPrice;
    private BigDecimal holdingValue;
    private BigDecimal dailyProfit;
    private BigDecimal cumulativeProfit;
    private String cumulativeReturnRate;
}
