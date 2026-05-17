package com.example.fund.funddata.domain.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 自选基金条目。
 */
@Data
@Entity
@Table(name = "watchlist")
public class WatchlistItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(name = "fund_code", nullable = false, length = 32)
    private String fundCode;

    @Column(name = "fund_name", length = 128)
    private String fundName;

    @Column(name = "created_at")
    private LocalDateTime addedAt;
}
