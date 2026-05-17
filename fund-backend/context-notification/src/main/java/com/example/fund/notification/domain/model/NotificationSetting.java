package com.example.fund.notification.domain.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "notification_setting")
public class NotificationSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "net_value_enabled")
    private boolean netValueEnabled;

    @Column(name = "threshold_enabled")
    private boolean thresholdEnabled;

    @Column(name = "report_enabled")
    private boolean reportEnabled;
}
