package com.example.fund.prediction.domain.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "prediction_task")
public class PredictionTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "fund_code", nullable = false, length = 32)
    private String fundCode;

    @Column(nullable = false, length = 32)
    private String method;

    @Column(name = "horizon_days")
    private int horizonDays;

    @Column(nullable = false, length = 16)
    private String status; // pending/completed

    @Column(name = "result_json", length = 1024)
    private String resultSummary;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @Column(name = "risk_warning", length = 512)
    private String riskWarning;
}
