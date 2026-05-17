package com.example.fund.analytics.domain.repository;

import com.example.fund.analytics.domain.model.ProfitStat;
import com.example.fund.analytics.domain.model.Report;

import java.util.List;

public interface AnalyticsRepository {

    ProfitStat getOverview(Long accountBookId);

    List<StructureItem> structureByDimension(Long accountBookId, String dimension);

    List<Report> listReports(Long accountBookId, String type);

    Report saveReport(Report report);

    class StructureItem {
        public String key;
        public String name;
        public double ratio;
    }
}
