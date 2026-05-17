package com.example.fund.account.domain.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "user_preference")
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(length = 16)
    private String language; // zh-CN / en-US

    @Column(length = 16)
    private String theme;    // light / dark

    @Column(name = "notifications_enabled")
    private boolean notificationsEnabled;
}
