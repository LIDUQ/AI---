package com.example.fund.funddata.infrastructure.adapter;

import com.example.fund.funddata.domain.model.Fund;
import com.example.fund.funddata.domain.model.MarketQuote;

import java.util.List;
import java.util.Optional;

/**
 * 第三方基金数据适配器抽象。
 *
 * 通过配置 fund.datasource.provider 切换不同实现（tiantian / alipay / mock），
 * 为应用层提供统一的基金数据访问接口。
 */
public interface FundDataClient {

    /**
     * 获取当前市场热点基金列表（用于首页/排行刷新）。
     */
    List<Fund> fetchHotFunds();

    /**
     * 获取单只基金的实时估值信息（估算净值与估算涨跌幅）。
     */
    MarketQuote fetchRealtimeQuote(String fundCode);

    /**
     * 获取单只基金的基础详情信息。
     */
    Optional<Fund> fetchFundDetail(String fundCode);

    /**
     * 获取单只基金的历史净值（按照 period 维度，如 1w/1m/3m/6m/1y）。
     */
    List<MarketQuote> fetchHistoryPrices(String fundCode, String period);

    /**
     * 获取基金排行榜。
     */
    List<Fund> fetchRankings(String type, String sortBy, int page, int size);
}
