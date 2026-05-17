package com.example.fund.account.domain.model;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 账户账本实体。
 */
@Data
@Entity
@Table(name = "account_book")
public class AccountBook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 128)
    private String name;
}
