package com.example.fund.analytics.application;

import com.example.fund.analytics.domain.model.ProfitStat;
import com.example.fund.analytics.domain.model.Report;
import com.example.fund.analytics.domain.repository.AnalyticsRepository;
import com.example.fund.shared.domain.DomainEventBus;
import com.example.fund.shared.domain.event.ReportGeneratedEvent;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnalyticsAppService {

    private final AnalyticsRepository repository;
    private final DomainEventBus eventBus;

    public AnalyticsAppService(AnalyticsRepository repository, DomainEventBus eventBus) {
        this.repository = repository;
        this.eventBus = eventBus;
    }

    public ProfitStat getOverview(Long accountBookId) {
        return repository.getOverview(accountBookId);
    }

    public List<AnalyticsRepository.StructureItem> structure(Long accountBookId, String dimension) {
        return repository.structureByDimension(accountBookId, dimension);
    }

    public List<Report> listReports(Long accountBookId, String type) {
        return repository.listReports(accountBookId, type);
    }

    public Report generateReport(Long accountBookId, String type) {
        Report report = new Report();
        report.setAccountBookId(accountBookId);
        report.setType(type);
        report.setGeneratedAt(LocalDateTime.now());
        report.setSummary("模拟生成" + type + "盈亏报告，仅供参考。");
        report = repository.saveReport(report);
        eventBus.publish(new ReportGeneratedEvent(report.getId(), accountBookId, type));
        return report;
    }

    public Report generateDailyReport(Long accountBookId) {
        return generateReport(accountBookId, "daily");
    }

    public Report generateWeeklyReport(Long accountBookId) {
        return generateReport(accountBookId, "weekly");
    }

    public Report generateMonthlyReport(Long accountBookId) {
        return generateReport(accountBookId, "monthly");
    }
}
