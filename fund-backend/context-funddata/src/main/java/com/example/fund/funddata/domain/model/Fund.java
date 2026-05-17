package com.example.fund.funddata.domain.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "fund")
public class Fund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String code;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 32)
    private String type;

    @Column(name = "risk_level", length = 32)
    private String riskLevel;

    @Column(length = 128)
    private String company;

    @Column(length = 128)
    private String manager;
}
