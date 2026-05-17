package com.example.fund.funddata.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class FundDetailResponse {

    private String fundCode;
    private String fundName;
    private String fundType;
    private String riskLevel;
    private String fundCompany;
    private String fundManager;
    private LocalDate establishmentDate;
    private String size;

    private BigDecimal latestPrice;
    private LocalDate priceDate;
    private BigDecimal estimatedPrice;
    private String estimatedGrowthRate;
    private String complianceNote;

    private List<TopHoldingItem> top10Holdings;

    @Data
    public static class TopHoldingItem {
        private String stockCode;
        private String stockName;
        private String percentage;
    }
}
