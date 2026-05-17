package com.example.fund.analytics.domain.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "profit_stat")
public class ProfitStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_book_id", nullable = false)
    private Long accountBookId;

    @Column(name = "stat_date")
    private LocalDate date;

    @Column(name = "daily_profit", precision = 19, scale = 4)
    private BigDecimal dailyProfit;

    @Column(name = "cumulative_profit", precision = 19, scale = 4)
    private BigDecimal cumulativeProfit;
}
