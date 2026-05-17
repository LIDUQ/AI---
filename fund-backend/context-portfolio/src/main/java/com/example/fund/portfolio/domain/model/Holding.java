package com.example.fund.portfolio.domain.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 持仓聚合根（简化版）。
 */
@Data
@Entity
@Table(name = "holding")
public class Holding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_book_id", nullable = false)
    private Long accountBookId;

    @Column(name = "fund_code", nullable = false, length = 32)
    private String fundCode;

    @Column(name = "fund_name", length = 128)
    private String fundName;

    @Column(name = "purchase_amount", precision = 19, scale = 4)
    private BigDecimal purchaseAmount;

    @Column(name = "purchase_price", precision = 19, scale = 4)
    private BigDecimal purchasePrice;

    @Column(precision = 19, scale = 4)
    private BigDecimal shares;

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Column(length = 64)
    private String platform;

    @Column(length = 64)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private HoldingStatus status = HoldingStatus.ACTIVE;
}
