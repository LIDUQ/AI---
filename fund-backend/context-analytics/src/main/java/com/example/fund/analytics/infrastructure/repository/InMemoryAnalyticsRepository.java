package com.example.fund.analytics.infrastructure.repository;

import com.example.fund.analytics.domain.model.ProfitStat;
import com.example.fund.analytics.domain.model.Report;
import com.example.fund.analytics.domain.repository.AnalyticsRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("mock")
public class InMemoryAnalyticsRepository implements AnalyticsRepository {

    private final List<Report> reports = new CopyOnWriteArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public ProfitStat getOverview(Long accountBookId) {
        ProfitStat stat = new ProfitStat();
        stat.setId(1L);
        stat.setAccountBookId(accountBookId);
        stat.setDate(LocalDate.now());
        stat.setDailyProfit(new BigDecimal("1500.00"));
        stat.setCumulativeProfit(new BigDecimal("25000.00"));
        return stat;
    }

    @Override
    public List<StructureItem> structureByDimension(Long accountBookId, String dimension) {
        List<StructureItem> list = new ArrayList<>();
        StructureItem s1 = new StructureItem();
        s1.key = "stock";
        s1.name = "股票型";
        s1.ratio = 0.6;
        list.add(s1);
        StructureItem s2 = new StructureItem();
        s2.key = "bond";
        s2.name = "债券型";
        s2.ratio = 0.4;
        list.add(s2);
        return list;
    }

    @Override
    public List<Report> listReports(Long accountBookId, String type) {
        if (reports.isEmpty()) {
            // 初始提供一份示例报告
            Report r = new Report();
            r.setId(idGenerator.getAndIncrement());
            r.setAccountBookId(accountBookId);
            r.setType(type != null ? type : "weekly");
            r.setGeneratedAt(LocalDateTime.now().minusDays(1));
            r.setSummary("上周总盈亏 1500.00 元，收益率 1.01%，持仓较为分散。");
            reports.add(r);
        }
        List<Report> result = new ArrayList<>();
        for (Report r : reports) {
            if (r.getAccountBookId().equals(accountBookId)
                && (type == null || type.equalsIgnoreCase(r.getType()))) {
                result.add(r);
            }
        }
        return result;
    }

    @Override
    public Report saveReport(Report report) {
        if (report.getId() == null) {
            report.setId(idGenerator.getAndIncrement());
        }
        reports.add(report);
        return report;
    }
}
