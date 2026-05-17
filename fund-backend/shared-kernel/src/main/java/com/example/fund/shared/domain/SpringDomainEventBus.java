package com.example.fund.shared.domain;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * 基于 Spring ApplicationEvent 的进程内领域事件总线实现。
 */
@Component
public class SpringDomainEventBus implements DomainEventBus {

    private final ApplicationEventPublisher publisher;

    public SpringDomainEventBus(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publish(DomainEvent event) {
        publisher.publishEvent(event);
    }
}
