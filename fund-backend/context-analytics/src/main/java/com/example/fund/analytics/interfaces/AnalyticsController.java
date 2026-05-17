package com.example.fund.analytics.interfaces;

import com.example.fund.analytics.application.AnalyticsAppService;
import com.example.fund.analytics.domain.model.ProfitStat;
import com.example.fund.analytics.domain.model.Report;
import com.example.fund.analytics.domain.repository.AnalyticsRepository;
import com.example.fund.shared.api.ApiResponse;
import com.example.fund.shared.api.PageResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsAppService appService;

    public AnalyticsController(AnalyticsAppService appService) {
        this.appService = appService;
    }

    @GetMapping("/overview")
    public ApiResponse<ProfitOverviewResponse> overview(@RequestParam("accountBookId") Long accountBookId) {
        ProfitStat stat = appService.getOverview(accountBookId);
        ProfitOverviewResponse resp = new ProfitOverviewResponse();
        resp.setTotalAssets(150000.00);
        resp.setDailyProfit(stat.getDailyProfit().doubleValue());
        resp.setDailyReturnRate("1.01%");
        resp.setCumulativeProfit(stat.getCumulativeProfit().doubleValue());
        resp.setCumulativeReturnRate("20.00%");
        resp.setProfitTrend(List.of(
            new ProfitOverviewResponse.TrendPoint("2026-05-06", 500.00),
            new ProfitOverviewResponse.TrendPoint("2026-05-07", 1500.00)
        ));
        return ApiResponse.success(resp);
    }

    @GetMapping("/structure-analysis")
    public ApiResponse<List<StructureItemResponse>> structure(@RequestParam("accountBookId") Long accountBookId,
                                                              @RequestParam("dimension") String dimension) {
        List<AnalyticsRepository.StructureItem> list = appService.structure(accountBookId, dimension);
        List<StructureItemResponse> result = list.stream().map(s -> {
            StructureItemResponse r = new StructureItemResponse();
            r.setKey(s.key);
            r.setName(s.name);
            r.setRatio(s.ratio);
            return r;
        }).collect(Collectors.toList());
        return ApiResponse.success(result);
    }

    @GetMapping("/reports")
    public ApiResponse<PageResult<ReportResponse>> reports(@RequestParam("accountBookId") Long accountBookId,
                                                           @RequestParam(value = "type", required = false) String type,
                                                           @RequestParam(value = "page", defaultValue = "1") int page,
                                                           @RequestParam(value = "size", defaultValue = "20") int size) {
        List<Report> list = appService.listReports(accountBookId, type);
        List<ReportResponse> result = list.stream().map(r -> {
            ReportResponse resp = new ReportResponse();
            resp.setId(r.getId());
            resp.setType(r.getType());
            resp.setGeneratedAt(r.getGeneratedAt());
            resp.setSummary(r.getSummary());
            resp.setFileUrl("https://object.example.com/report/" + r.getId() + ".pdf");
            return resp;
        }).collect(Collectors.toList());
        PageResult<ReportResponse> pageResult = new PageResult<>(result.size(), page, size, result);
        return ApiResponse.success(pageResult);
    }

    @PostMapping("/reports/generate")
    public ApiResponse<ReportResponse> generate(@RequestParam("accountBookId") Long accountBookId,
                                                @RequestParam("type") String type) {
        Report r = appService.generateReport(accountBookId, type);
        ReportResponse resp = new ReportResponse();
        resp.setId(r.getId());
        resp.setType(r.getType());
        resp.setGeneratedAt(r.getGeneratedAt());
        resp.setSummary(r.getSummary());
        resp.setFileUrl("https://object.example.com/report/" + r.getId() + ".pdf");
        return ApiResponse.success(resp);
    }
}
