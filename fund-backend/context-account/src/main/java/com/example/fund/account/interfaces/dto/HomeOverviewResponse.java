package com.example.fund.account.interfaces.dto;

import lombok.Data;

import java.util.List;

/**
 * 首页总览与市场热点（静态模拟）。
 */
@Data
public class HomeOverviewResponse {

    private double totalAssets;
    private double dailyProfit;
    private double cumulativeProfit;
    private int holdingsCount;
    private int unreadNotificationCount;
    private String riskNotice;
    private List<HotFundItem> hotFunds;

    @Data
    public static class HotFundItem {
        private String fundCode;
        private String fundName;
        private String growthRate;
    }
}
