package com.example.fund.analytics.domain.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "report")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_book_id", nullable = false)
    private Long accountBookId;

    @Column(length = 16, nullable = false)
    private String type; // daily/weekly/monthly

    @Column(name = "created_at")
    private LocalDateTime generatedAt;

    @Column(length = 512)
    private String summary;

    @Column(name = "file_url", length = 512)
    private String fileUrl;
}
