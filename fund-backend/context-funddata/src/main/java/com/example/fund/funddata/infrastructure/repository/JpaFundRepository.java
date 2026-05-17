package com.example.fund.funddata.infrastructure.repository;

import com.example.fund.funddata.domain.model.Fund;
import com.example.fund.funddata.domain.model.MarketQuote;
import com.example.fund.funddata.domain.repository.FundRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!mock")
@Transactional
public class JpaFundRepository implements FundRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Fund> search(String keyword, int limit) {
        String like = "%" + keyword + "%";
        return entityManager.createQuery("select f from Fund f where f.code like :kw or f.name like :kw", Fund.class)
                .setParameter("kw", like)
                .setMaxResults(limit)
                .getResultList();
    }

    @Override
    public Optional<Fund> findByCode(String code) {
        List<Fund> list = entityManager.createQuery("select f from Fund f where f.code = :code", Fund.class)
                .setParameter("code", code)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public Optional<MarketQuote> findLatestQuote(String code) {
        List<MarketQuote> list = entityManager.createQuery("select q from MarketQuote q where q.fundCode = :code order by q.priceDate desc", MarketQuote.class)
                .setParameter("code", code)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public List<MarketQuote> findHistory(String code, LocalDate from) {
        var query = entityManager.createQuery("select q from MarketQuote q where q.fundCode = :code" +
                        (from != null ? " and q.priceDate >= :from" : "") +
                        " order by q.priceDate asc", MarketQuote.class)
                .setParameter("code", code);
        if (from != null) {
            query.setParameter("from", from);
        }
        return query.getResultList();
    }

    @Override
    public List<Fund> findRankings(String type, String sortBy, int page, int size) {
        // 简化实现：仅按代码排序，不做真实涨跌幅计算，主要用于验证接口与缓存
        String jpql = "select f from Fund f";
        if (type != null && !type.isBlank()) {
            jpql += " where f.type = :type";
        }
        jpql += " order by f.code";
        var query = entityManager.createQuery(jpql, Fund.class);
        if (type != null && !type.isBlank()) {
            query.setParameter("type", type);
        }
        return query.setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public void saveLatestQuote(MarketQuote quote) {
        if (quote == null) {
            return;
        }
        if (quote.getId() == null) {
            entityManager.persist(quote);
        } else {
            entityManager.merge(quote);
        }
    }
}
