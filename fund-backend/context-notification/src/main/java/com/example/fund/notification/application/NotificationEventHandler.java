package com.example.fund.notification.application;

import com.example.fund.shared.domain.event.HoldingUpdatedEvent;
import com.example.fund.shared.domain.event.ReportGeneratedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 监听跨上下文领域事件，生成通知记录。
 */
@Component
public class NotificationEventHandler {

    private final NotificationAppService notificationAppService;

    public NotificationEventHandler(NotificationAppService notificationAppService) {
        this.notificationAppService = notificationAppService;
    }

    @EventListener
    public void onReportGenerated(ReportGeneratedEvent event) {
        notificationAppService.createReportNotification(event.getAccountBookId(), event.getReportType());
    }

    @EventListener
    public void onHoldingUpdated(HoldingUpdatedEvent event) {
        // 简单处理：任意持仓变更都生成一条“持仓已更新”的通知
        notificationAppService.createHoldingUpdatedNotification(event.getAccountBookId());
    }
}
