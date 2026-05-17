package com.example.fund.funddata.domain.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "market_quote")
public class MarketQuote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fund_code", nullable = false, length = 32)
    private String fundCode;

    @Column(name = "price_date")
    private LocalDate priceDate;

    @Column(name = "nav", precision = 19, scale = 4)
    private BigDecimal latestPrice;

    @Column(name = "estimate", precision = 19, scale = 4)
    private BigDecimal estimatedPrice;

    @Column(name = "growth_rate", precision = 10, scale = 4)
    private BigDecimal estimatedGrowthRate;
}
