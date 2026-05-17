package com.example.fund.analytics.interfaces;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfitOverviewResponse {

    private double totalAssets;
    private double dailyProfit;
    private String dailyReturnRate;
    private double cumulativeProfit;
    private String cumulativeReturnRate;
    private List<TrendPoint> profitTrend;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendPoint {
        private String date;
        private double profit;
    }
}
