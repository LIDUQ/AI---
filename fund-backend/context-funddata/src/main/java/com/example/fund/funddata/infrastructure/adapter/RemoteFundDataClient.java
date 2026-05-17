package com.example.fund.funddata.infrastructure.adapter;

import com.example.fund.funddata.domain.model.Fund;
import com.example.fund.funddata.domain.model.MarketQuote;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 通用远程基金数据 HTTP 客户端占位实现。
 *
 * 当前用于预留支付宝等其他数据源的扩展点：当 fund.datasource.provider=alipay 时生效。
 * 具体对接第三方 API 时，可在此类中补充真实请求与解析逻辑。
 */
@Component
@ConditionalOnProperty(name = "fund.datasource.provider", havingValue = "alipay")
public class RemoteFundDataClient implements FundDataClient {

    private static final Logger log = LoggerFactory.getLogger(RemoteFundDataClient.class);

    private final WebClient webClient;

    public RemoteFundDataClient(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    @Override
    public List<Fund> fetchHotFunds() {
        log.debug("[RemoteFundDataClient] fetchHotFunds is not implemented yet, return empty list.");
        return Collections.emptyList();
    }

    @Override
    public MarketQuote fetchRealtimeQuote(String fundCode) {
        log.debug("[RemoteFundDataClient] fetchRealtimeQuote is not implemented yet, return null.");
        return null;
    }

    @Override
    public Optional<Fund> fetchFundDetail(String fundCode) {
        log.debug("[RemoteFundDataClient] fetchFundDetail is not implemented yet, return empty.");
        return Optional.empty();
    }

    @Override
    public List<MarketQuote> fetchHistoryPrices(String fundCode, String period) {
        log.debug("[RemoteFundDataClient] fetchHistoryPrices is not implemented yet, return empty list.");
        return Collections.emptyList();
    }

    @Override
    public List<Fund> fetchRankings(String type, String sortBy, int page, int size) {
        log.debug("[RemoteFundDataClient] fetchRankings is not implemented yet, return empty list.");
        return Collections.emptyList();
    }
}
