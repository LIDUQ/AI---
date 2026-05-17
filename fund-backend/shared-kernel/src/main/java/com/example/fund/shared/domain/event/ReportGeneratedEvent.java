package com.example.fund.shared.domain.event;

import com.example.fund.shared.domain.DomainEvent;
import lombok.Getter;

/**
 * 盈亏报告生成事件，用于通知提醒模块推送报告。
 */
@Getter
public class ReportGeneratedEvent extends DomainEvent {

    private final Long reportId;
    private final Long accountBookId;
    private final String reportType; // daily/weekly/monthly

    public ReportGeneratedEvent(Long reportId, Long accountBookId, String reportType) {
        this.reportId = reportId;
        this.accountBookId = accountBookId;
        this.reportType = reportType;
    }
}
