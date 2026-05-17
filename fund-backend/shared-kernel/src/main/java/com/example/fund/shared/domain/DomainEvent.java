package com.example.fund.shared.domain;

import lombok.Getter;

import java.time.Instant;

/**
 * 简单领域事件基类，预留进程内事件总线使用。
 */
@Getter
public abstract class DomainEvent {

    private final Instant occurredAt = Instant.now();
}
