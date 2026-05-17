package com.example.fund.notification.domain.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notification")
public class NotificationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(length = 32, nullable = false)
    private String type; // netValue, threshold, report

    @Column(length = 256, nullable = false)
    private String title;

    @Column(length = 512)
    private String content;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
