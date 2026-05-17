package com.example.fund.analytics.infrastructure.repository;

import com.example.fund.analytics.domain.model.ProfitStat;
import com.example.fund.analytics.domain.model.Report;
import com.example.fund.analytics.domain.repository.AnalyticsRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
@Profile("!mock")
@Transactional
public class JpaAnalyticsRepository implements AnalyticsRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public ProfitStat getOverview(Long accountBookId) {
        List<ProfitStat> list = entityManager.createQuery("select p from ProfitStat p where p.accountBookId = :bookId order by p.date desc", ProfitStat.class)
                .setParameter("bookId", accountBookId)
                .setMaxResults(1)
                .getResultList();
        if (!list.isEmpty()) {
            return list.get(0);
        }
        // 没有数据时返回一条默认统计
        ProfitStat stat = new ProfitStat();
        stat.setAccountBookId(accountBookId);
        stat.setDate(LocalDate.now());
        stat.setDailyProfit(BigDecimal.ZERO);
        stat.setCumulativeProfit(BigDecimal.ZERO);
        return stat;
    }

    @Override
    public List<StructureItem> structureByDimension(Long accountBookId, String dimension) {
        // 结构分析通常依赖更复杂的统计逻辑，此处保留简化实现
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
        String jpql = "select r from Report r where r.accountBookId = :bookId";
        if (type != null && !type.isBlank()) {
            jpql += " and r.type = :type";
        }
        jpql += " order by r.generatedAt desc";
        var query = entityManager.createQuery(jpql, Report.class)
                .setParameter("bookId", accountBookId);
        if (type != null && !type.isBlank()) {
            query.setParameter("type", type);
        }
        return query.getResultList();
    }

    @Override
    public Report saveReport(Report report) {
        if (report.getGeneratedAt() == null) {
            report.setGeneratedAt(LocalDateTime.now());
        }
        if (report.getId() == null) {
            entityManager.persist(report);
            return report;
        } else {
            return entityManager.merge(report);
        }
    }
}
