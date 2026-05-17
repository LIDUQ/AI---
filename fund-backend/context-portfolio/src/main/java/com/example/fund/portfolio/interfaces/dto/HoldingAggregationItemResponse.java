package com.example.fund.portfolio.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 按分类或平台聚合后的持仓视图。
 */
@Data
public class HoldingAggregationItemResponse {

    /** 聚合维度 key，例如分类编码或平台标识 */
    private String key;
    /** 展示名称，例如分类名或平台名 */
    private String name;
    /** 总市值 */
    private BigDecimal totalHoldingValue;
    /** 累计盈亏 */
    private BigDecimal cumulativeProfit;
    /** 占比（0-1 之间） */
    private double ratio;
}
