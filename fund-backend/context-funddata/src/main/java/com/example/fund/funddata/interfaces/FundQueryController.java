package com.example.fund.funddata.interfaces;

import com.example.fund.funddata.application.FundQueryAppService;
import com.example.fund.funddata.domain.model.Fund;
import com.example.fund.funddata.domain.model.MarketQuote;
import com.example.fund.funddata.domain.model.WatchlistItem;
import com.example.fund.funddata.interfaces.dto.FundDetailResponse;
import com.example.fund.funddata.interfaces.dto.FundSearchItemResponse;
import com.example.fund.funddata.interfaces.dto.WatchlistItemResponse;
import com.example.fund.shared.api.ApiResponse;
import com.example.fund.shared.api.PageResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/fund-data/funds")
public class FundQueryController {

    private final FundQueryAppService appService;

    public FundQueryController(FundQueryAppService appService) {
        this.appService = appService;
    }

    @GetMapping("/search")
    public ApiResponse<List<FundSearchItemResponse>> search(@RequestParam("keyword") String keyword,
                                                            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        List<Fund> funds = appService.search(keyword, limit);
        List<FundSearchItemResponse> list = funds.stream().map(f -> {
            FundSearchItemResponse r = new FundSearchItemResponse();
            r.setFundCode(f.getCode());
            r.setFundName(f.getName());
            r.setFundType(f.getType());
            appService.findLatestQuote(f.getCode()).ifPresent(q -> {
                if (q.getEstimatedGrowthRate() != null) {
                    r.setEstimatedGrowthRate(q.getEstimatedGrowthRate().toPlainString() + "%");
                }
            });
            return r;
        }).collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @GetMapping("/search/history")
    public ApiResponse<List<String>> searchHistory() {
        return ApiResponse.success(appService.listSearchHistory());
    }

    @DeleteMapping("/search/history")
    public ApiResponse<Void> clearSearchHistory() {
        appService.clearSearchHistory();
        return ApiResponse.success(null);
    }

    @GetMapping("/search/hot")
    public ApiResponse<List<String>> hotSearch(@RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ApiResponse.success(appService.listHotSearch(limit));
    }

    @GetMapping("/{code}")
    public ApiResponse<FundDetailResponse> detail(@PathVariable("code") String code) {
        Fund fund = appService.findByCode(code)
            .orElseThrow(() -> new IllegalArgumentException("Fund not found"));
        FundDetailResponse resp = new FundDetailResponse();
        resp.setFundCode(fund.getCode());
        resp.setFundName(fund.getName());
        resp.setFundType(fund.getType());
        resp.setRiskLevel(fund.getRiskLevel());
        resp.setFundCompany(fund.getCompany());
        resp.setFundManager(fund.getManager());
        resp.setEstablishmentDate(LocalDate.of(2015, 5, 5));
        resp.setSize("50.18亿");
        appService.findLatestQuote(code).ifPresent(q -> {
            resp.setLatestPrice(q.getLatestPrice());
            resp.setPriceDate(q.getPriceDate());
            resp.setEstimatedPrice(q.getEstimatedPrice());
            if (q.getEstimatedGrowthRate() != null) {
                resp.setEstimatedGrowthRate(q.getEstimatedGrowthRate().toPlainString() + "%");
            }
        });
        resp.setComplianceNote("估算值基于基金最新季报持仓推算，与实际净值可能存在偏差，仅供参考");
        List<FundDetailResponse.TopHoldingItem> tops = new ArrayList<>();
        FundDetailResponse.TopHoldingItem item = new FundDetailResponse.TopHoldingItem();
        item.setStockCode("00700.HK");
        item.setStockName("腾讯控股");
        item.setPercentage("9.80%");
        tops.add(item);
        resp.setTop10Holdings(tops);
        return ApiResponse.success(resp);
    }

    @GetMapping("/{code}/history-prices")
    public ApiResponse<List<HistoryPriceItem>> history(@PathVariable("code") String code,
                                                       @RequestParam(value = "period", defaultValue = "1y") String period) {
        List<MarketQuote> list = appService.history(code, period);
        List<HistoryPriceItem> result = list.stream().map(q -> {
            HistoryPriceItem item = new HistoryPriceItem();
            item.setDate(q.getPriceDate());
            item.setPrice(q.getLatestPrice());
            return item;
        }).collect(Collectors.toList());
        return ApiResponse.success(result);
    }

    @GetMapping("/rankings")
    public ApiResponse<PageResult<RankingItem>> rankings(@RequestParam(value = "type", defaultValue = "all") String type,
                                                         @RequestParam(value = "sortBy", defaultValue = "daily") String sortBy,
                                                         @RequestParam(value = "page", defaultValue = "1") int page,
                                                         @RequestParam(value = "size", defaultValue = "20") int size) {
        List<Fund> list = appService.rankings(type, sortBy, page, size);
        List<RankingItem> items = list.stream().map(f -> {
            RankingItem item = new RankingItem();
            item.setFundCode(f.getCode());
            item.setFundName(f.getName());
            item.setLatestPrice("1.3500");
            item.setGrowthRate("3.21%");
            return item;
        }).collect(Collectors.toList());
        PageResult<RankingItem> pageResult = new PageResult<>(items.size(), page, size, items);
        return ApiResponse.success(pageResult);
    }

    // ------- 自选基金 -------

    @GetMapping("/watchlist")
    public ApiResponse<List<WatchlistItemResponse>> watchlist() {
        List<WatchlistItem> list = appService.listWatchlist();
        List<WatchlistItemResponse> result = list.stream().map(i -> {
            WatchlistItemResponse r = new WatchlistItemResponse();
            r.setId(i.getId());
            r.setFundCode(i.getFundCode());
            r.setFundName(i.getFundName());
            r.setAddedAt(i.getAddedAt());
            return r;
        }).collect(Collectors.toList());
        return ApiResponse.success(result);
    }

    @PostMapping("/watchlist/{code}")
    public ApiResponse<WatchlistItemResponse> addToWatchlist(@PathVariable("code") String code) {
        WatchlistItem item = appService.addToWatchlist(code);
        WatchlistItemResponse resp = new WatchlistItemResponse();
        resp.setId(item.getId());
        resp.setFundCode(item.getFundCode());
        resp.setFundName(item.getFundName());
        resp.setAddedAt(item.getAddedAt());
        return ApiResponse.success(resp);
    }

    @DeleteMapping("/watchlist/{code}")
    public ApiResponse<Void> removeFromWatchlist(@PathVariable("code") String code) {
        appService.removeFromWatchlist(code);
        return ApiResponse.success(null);
    }

    public static class HistoryPriceItem {
        private LocalDate date;
        private java.math.BigDecimal price;

        public LocalDate getDate() {
            return date;
        }

        public void setDate(LocalDate date) {
            this.date = date;
        }

        public java.math.BigDecimal getPrice() {
            return price;
        }

        public void setPrice(java.math.BigDecimal price) {
            this.price = price;
        }
    }

    public static class RankingItem {
        private String fundCode;
        private String fundName;
        private String latestPrice;
        private String growthRate;

        public String getFundCode() {
            return fundCode;
        }

        public void setFundCode(String fundCode) {
            this.fundCode = fundCode;
        }

        public String getFundName() {
            return fundName;
        }

        public void setFundName(String fundName) {
            this.fundName = fundName;
        }

        public String getLatestPrice() {
            return latestPrice;
        }

        public void setLatestPrice(String latestPrice) {
            this.latestPrice = latestPrice;
        }

        public String getGrowthRate() {
            return growthRate;
        }

        public void setGrowthRate(String growthRate) {
            this.growthRate = growthRate;
        }
    }
}
