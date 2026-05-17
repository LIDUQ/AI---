package com.example.fund.funddata.infrastructure.repository;

import com.example.fund.funddata.domain.model.Fund;
import com.example.fund.funddata.domain.model.MarketQuote;
import com.example.fund.funddata.domain.repository.FundRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("mock")
public class InMemoryFundRepository implements FundRepository {

    private final List<Fund> funds = new ArrayList<>();
    private final List<MarketQuote> quotes = new ArrayList<>();

    public InMemoryFundRepository() {
        Fund fund = new Fund();
        fund.setCode("001186");
        fund.setName("前海开源沪港深优势精选混合A");
        fund.setType("混合型");
        fund.setRiskLevel("中高风险");
        fund.setCompany("前海开源基金");
        fund.setManager("曲扬");
        funds.add(fund);

        MarketQuote q1 = new MarketQuote();
        q1.setFundCode("001186");
        q1.setLatestPrice(new BigDecimal("1.3500"));
        q1.setEstimatedPrice(new BigDecimal("1.3669"));
        q1.setEstimatedGrowthRate(new BigDecimal("0.0125"));
        q1.setPriceDate(LocalDate.now().minusDays(1));
        quotes.add(q1);
    }

    @Override
    public List<Fund> search(String keyword, int limit) {
        if (keyword == null || keyword.isBlank()) {
            return Collections.emptyList();
        }
        String k = keyword.toLowerCase();
        List<Fund> result = new ArrayList<>();
        for (Fund f : funds) {
            if (f.getCode().contains(k) || f.getName().toLowerCase().contains(k)) {
                result.add(f);
            }
        }
        if (result.size() > limit) {
            return result.subList(0, limit);
        }
        return result;
    }

    @Override
    public Optional<Fund> findByCode(String code) {
        return funds.stream().filter(f -> f.getCode().equals(code)).findFirst();
    }

    @Override
    public Optional<MarketQuote> findLatestQuote(String code) {
        return quotes.stream().filter(q -> q.getFundCode().equals(code)).findFirst();
    }

    @Override
    public List<MarketQuote> findHistory(String code, LocalDate from) {
        List<MarketQuote> list = new ArrayList<>();
        for (MarketQuote q : quotes) {
            if (q.getFundCode().equals(code) && (from == null || !q.getPriceDate().isBefore(from))) {
                list.add(q);
            }
        }
        return list;
    }

    @Override
    public List<Fund> findRankings(String type, String sortBy, int page, int size) {
        // 简化：总是返回同一只基金
        return List.of(funds.get(0));
    }

    @Override
    public void saveLatestQuote(MarketQuote quote) {
        if (quote == null || quote.getFundCode() == null) {
            return;
        }
        // 覆盖同一基金代码的旧记录，保持内存实现简单可控
        quotes.removeIf(q -> quote.getFundCode().equals(q.getFundCode()));
        quotes.add(quote);
    }
}
