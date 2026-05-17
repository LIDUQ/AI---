package com.example.fund.funddata.interfaces.dto;

import lombok.Data;

@Data
public class FundSearchItemResponse {

    private String fundCode;
    private String fundName;
    private String fundType;
    private String estimatedGrowthRate;
}
