package com.example.fund.portfolio.interfaces.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HoldingUpdateRequest {

    @NotNull
    @Min(0)
    private BigDecimal purchaseAmount;

    @NotNull
    @Min(0)
    private BigDecimal purchasePrice;

    @NotNull
    @Min(0)
    private BigDecimal shares;

    @NotNull
    private String purchaseDate;

    private String platform;

    private String category;
}
