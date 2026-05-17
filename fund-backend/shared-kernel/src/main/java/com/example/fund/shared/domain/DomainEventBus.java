package com.example.fund.shared.domain;

/**
 * 领域事件总线接口，用于在进程内发布领域事件。
 */
public interface DomainEventBus {

    /**
     * 发布一个领域事件，在当前进程内异步/同步分发给订阅者。
     * 当前实现基于 Spring ApplicationEvent，多数场景可视为同步调用。
     */
    void publish(DomainEvent event);
}
