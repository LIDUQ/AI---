package com.example.fund.funddata.infrastructure.adapter;

import com.example.fund.funddata.domain.model.Fund;
import com.example.fund.funddata.domain.model.MarketQuote;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 开发/联调环境使用的本地 JSON 模拟适配器。
 *
 * 通过 fund.datasource.provider=mock 激活，不访问外网，保证在无网络、无真实数据源时也能正常运行。
 */
@Component
@ConditionalOnProperty(name = "fund.datasource.provider", havingValue = "mock", matchIfMissing = true)
public class MockFundDataClient implements FundDataClient {

    private static final Logger log = LoggerFactory.getLogger(MockFundDataClient.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<Fund> fetchHotFunds() {
        ClassPathResource resource = new ClassPathResource("mock/fund_hot_list.json");
        try (InputStream is = resource.getInputStream()) {
            return objectMapper.readValue(is, new TypeReference<List<Fund>>() {});
        } catch (IOException e) {
            log.warn("failed to read mock fund_hot_list.json", e);
            return Collections.emptyList();
        }
    }

    @Override
    public MarketQuote fetchRealtimeQuote(String fundCode) {
        // mock 环境下不做真实估值，直接返回 null，让上层回退到本地仓储或模拟数据。
        return null;
    }

    @Override
    public Optional<Fund> fetchFundDetail(String fundCode) {
        // 保持简单：详情仍由本地 FundRepository 提供，这里返回 empty。
        return Optional.empty();
    }

    @Override
    public List<MarketQuote> fetchHistoryPrices(String fundCode, String period) {
        // 历史净值由 FundRepository 的内存/H2 数据模拟，这里返回空列表。
        return Collections.emptyList();
    }

    @Override
    public List<Fund> fetchRankings(String type, String sortBy, int page, int size) {
        // 排行仍由 FundRepository 提供，远程 mock 返回空列表，交给上层回退。
        return Collections.emptyList();
    }
}
