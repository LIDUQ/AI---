package com.example.fund.funddata.domain.repository;

import com.example.fund.funddata.domain.model.Fund;
import com.example.fund.funddata.domain.model.MarketQuote;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FundRepository {

    List<Fund> search(String keyword, int limit);

    Optional<Fund> findByCode(String code);

    Optional<MarketQuote> findLatestQuote(String code);

    List<MarketQuote> findHistory(String code, LocalDate from);

    List<Fund> findRankings(String type, String sortBy, int page, int size);

    /**
     * 保存一条最新行情记录（可按基金维度追加一条记录，用于后续查询与走势绘制）。
     */
    void saveLatestQuote(MarketQuote quote);
}
