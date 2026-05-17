package com.example.fund.boot;

import com.example.fund.analytics.application.AnalyticsAppService;
import com.example.fund.funddata.application.FundQueryAppService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 简单的定时任务配置：模拟数据刷新与报表生成。
 */
@Component
public class SchedulingTasks {

    private final FundQueryAppService fundQueryAppService;
    private final AnalyticsAppService analyticsAppService;

    public SchedulingTasks(FundQueryAppService fundQueryAppService,
                           AnalyticsAppService analyticsAppService) {
        this.fundQueryAppService = fundQueryAppService;
        this.analyticsAppService = analyticsAppService;
    }

    /**
     * 每日模拟刷新基金数据（仅调用占位方法，不访问外部网络）。
     */
    @Scheduled(cron = "0 0 18 * * ?")
    public void refreshFundDataDaily() {
        fundQueryAppService.refreshMockData();
    }

    /**
     * 每日生成当日盈亏报告。
     */
    @Scheduled(cron = "0 30 18 * * ?")
    public void generateDailyReport() {
        analyticsAppService.generateDailyReport(1L);
    }

    /**
     * 每周一生成上周盈亏周报。
     */
    @Scheduled(cron = "0 0 9 * * MON")
    public void generateWeeklyReport() {
        analyticsAppService.generateWeeklyReport(1L);
    }

    /**
     * 每月 1 日生成上月盈亏月报。
     */
    @Scheduled(cron = "0 0 9 1 * ?")
    public void generateMonthlyReport() {
        analyticsAppService.generateMonthlyReport(1L);
    }
}
