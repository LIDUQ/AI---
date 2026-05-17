package com.example.fund.portfolio.interfaces.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HoldingCreateRequest {

    @NotNull
    private Long accountBookId;

    @NotBlank
    private String fundCode;

    private String fundName;

    @NotNull
    @Min(0)
    private BigDecimal purchaseAmount;

    @NotNull
    @Min(0)
    private BigDecimal purchasePrice;

    @NotNull
    @Min(0)
    private BigDecimal shares;

    @NotBlank
    private String purchaseDate; // ISO 日期字符串

    private String platform;

    private String category;
}
