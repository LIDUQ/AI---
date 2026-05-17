package com.example.fund.portfolio.interfaces;

import com.example.fund.portfolio.application.HoldingAppService;
import com.example.fund.portfolio.domain.model.Holding;
import com.example.fund.portfolio.domain.model.OcrHoldingCandidate;
import com.example.fund.portfolio.domain.model.OcrJob;
import com.example.fund.portfolio.interfaces.dto.*;
import com.example.fund.shared.api.ApiResponse;
import com.example.fund.shared.api.PageResult;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/portfolio/holdings")
public class HoldingsController {

    private final HoldingAppService holdingAppService;

    public HoldingsController(HoldingAppService holdingAppService) {
        this.holdingAppService = holdingAppService;
    }

    @PostMapping
    public ApiResponse<Long> createHolding(@RequestBody @Valid HoldingCreateRequest request) {
        Holding holding = holdingAppService.createHolding(
            request.getAccountBookId(),
            request.getFundCode(),
            request.getFundName(),
            request.getPurchaseAmount(),
            request.getPurchasePrice(),
            request.getShares(),
            LocalDate.parse(request.getPurchaseDate()),
            request.getPlatform(),
            request.getCategory()
        );
        return ApiResponse.success(holding.getId());
    }

    @PutMapping("/{id}")
    public ApiResponse<Boolean> updateHolding(@PathVariable("id") Long id,
                                              @RequestBody @Valid HoldingUpdateRequest request) {
        holdingAppService.updateHolding(
            id,
            request.getPurchaseAmount(),
            request.getPurchasePrice(),
            request.getShares(),
            LocalDate.parse(request.getPurchaseDate()),
            request.getPlatform(),
            request.getCategory()
        );
        return ApiResponse.success(Boolean.TRUE);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> deleteHolding(@PathVariable("id") Long id) {
        holdingAppService.deleteHolding(id);
        return ApiResponse.success(Boolean.TRUE);
    }

    @PostMapping("/{id}/restore")
    public ApiResponse<Boolean> restoreHolding(@PathVariable("id") Long id) {
        holdingAppService.restoreHolding(id);
        return ApiResponse.success(Boolean.TRUE);
    }

    @GetMapping
    public ApiResponse<PageResult<HoldingResponse>> listHoldings(@RequestParam("accountBookId") Long accountBookId,
                                                                 @RequestParam(value = "page", defaultValue = "1") int page,
                                                                 @RequestParam(value = "size", defaultValue = "20") int size) {
        List<Holding> holdings = holdingAppService.listHoldings(accountBookId, page, size);
        long total = holdingAppService.countHoldings(accountBookId);
        List<HoldingResponse> list = holdings.stream().map(this::toResponse).collect(Collectors.toList());
        PageResult<HoldingResponse> pageResult = new PageResult<>(total, page, size, list);
        return ApiResponse.success(pageResult);
    }

    @GetMapping("/history")
    public ApiResponse<List<HoldingResponse>> history(@RequestParam("accountBookId") Long accountBookId) {
        List<Holding> history = holdingAppService.listHistoryHoldings(accountBookId);
        List<HoldingResponse> list = history.stream().map(this::toResponse).collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @PostMapping("/batch-import")
    public ApiResponse<HoldingBatchImportResultResponse> batchImport(@RequestBody @Valid HoldingBatchImportRequest request) {
        int total = request.getItems() != null ? request.getItems().size() : 0;
        int success = 0;
        if (request.getItems() != null) {
            for (HoldingCreateRequest item : request.getItems()) {
                try {
                    HoldingCreateRequest actual = new HoldingCreateRequest();
                    actual.setAccountBookId(request.getAccountBookId());
                    actual.setFundCode(item.getFundCode());
                    actual.setFundName(item.getFundName());
                    actual.setPurchaseAmount(item.getPurchaseAmount());
                    actual.setPurchasePrice(item.getPurchasePrice());
                    actual.setShares(item.getShares());
                    actual.setPurchaseDate(item.getPurchaseDate());
                    actual.setPlatform(item.getPlatform());
                    actual.setCategory(item.getCategory());
                    createHolding(actual);
                    success++;
                } catch (Exception ignored) {
                    // 模拟导入失败场景：忽略单条错误
                }
            }
        }
        HoldingBatchImportResultResponse resp = new HoldingBatchImportResultResponse();
        resp.setTotal(total);
        resp.setSuccess(success);
        resp.setFailed(total - success);
        return ApiResponse.success(resp);
    }

    @PostMapping("/refresh")
    public ApiResponse<Integer> refresh(@RequestParam("accountBookId") Long accountBookId) {
        int count = holdingAppService.refreshHoldings(accountBookId);
        return ApiResponse.success(count);
    }

    @GetMapping("/by-category")
    public ApiResponse<List<HoldingAggregationItemResponse>> byCategory(@RequestParam("accountBookId") Long accountBookId) {
        List<Holding> all = holdingAppService.listAllHoldings(accountBookId);
        return ApiResponse.success(aggregate(all, true));
    }

    @GetMapping("/by-platform")
    public ApiResponse<List<HoldingAggregationItemResponse>> byPlatform(@RequestParam("accountBookId") Long accountBookId) {
        List<Holding> all = holdingAppService.listAllHoldings(accountBookId);
        return ApiResponse.success(aggregate(all, false));
    }

    private List<HoldingAggregationItemResponse> aggregate(List<Holding> holdings, boolean byCategory) {
        Map<String, List<Holding>> grouped = holdings.stream().collect(Collectors.groupingBy(h -> {
            String key = byCategory ? h.getCategory() : h.getPlatform();
            return key != null ? key : "未分类";
        }));
        BigDecimal totalValue = holdings.stream()
            .map(this::calcHoldingValue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return grouped.entrySet().stream().map(e -> {
            BigDecimal groupValue = e.getValue().stream()
                .map(this::calcHoldingValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal groupProfit = e.getValue().stream()
                .map(this::calcProfit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            HoldingAggregationItemResponse r = new HoldingAggregationItemResponse();
            r.setKey(e.getKey());
            r.setName(e.getKey());
            r.setTotalHoldingValue(groupValue);
            r.setCumulativeProfit(groupProfit);
            double ratio = BigDecimal.ZERO.compareTo(totalValue) == 0
                ? 0.0
                : groupValue.divide(totalValue, 4, BigDecimal.ROUND_HALF_UP).doubleValue();
            r.setRatio(ratio);
            return r;
        }).collect(Collectors.toList());
    }

    private BigDecimal calcHoldingValue(Holding holding) {
        BigDecimal currentPrice = holding.getPurchasePrice().multiply(BigDecimal.valueOf(1.05));
        return currentPrice.multiply(holding.getShares());
    }

    private BigDecimal calcProfit(Holding holding) {
        BigDecimal cost = holding.getPurchasePrice().multiply(holding.getShares());
        return calcHoldingValue(holding).subtract(cost);
    }

    private HoldingResponse toResponse(Holding holding) {
        HoldingResponse resp = new HoldingResponse();
        resp.setId(holding.getId());
        resp.setFundCode(holding.getFundCode());
        resp.setFundName(holding.getFundName());
        resp.setShares(holding.getShares());
        BigDecimal currentPrice = holding.getPurchasePrice().multiply(BigDecimal.valueOf(1.05));
        resp.setCurrentPrice(currentPrice);
        BigDecimal holdingValue = currentPrice.multiply(holding.getShares());
        resp.setHoldingValue(holdingValue);
        BigDecimal cost = holding.getPurchasePrice().multiply(holding.getShares());
        BigDecimal profit = holdingValue.subtract(cost);
        resp.setDailyProfit(profit.multiply(BigDecimal.valueOf(0.1))); // 简单模拟
        resp.setCumulativeProfit(profit);
        resp.setCumulativeReturnRate("9.76%");
        return resp;
    }

    @PostMapping("/ocr-jobs")
    public ApiResponse<Long> createOcrJob(@RequestBody @Valid OcrJobCreateRequest request) {
        OcrJob job = holdingAppService.createOcrJob(request.getImageUrl());
        return ApiResponse.success(job.getId());
    }

    @GetMapping("/ocr-jobs/{jobId}")
    public ApiResponse<OcrJobResponse> getOcrJob(@PathVariable("jobId") Long jobId) {
        OcrJob job = holdingAppService.getOcrJob(jobId);
        OcrJobResponse resp = new OcrJobResponse();
        resp.setJobId(job.getId());
        resp.setStatus(job.getStatus().name().toLowerCase());
        List<OcrHoldingCandidateResponse> result = job.getCandidates().stream().map(this::toCandidateResp)
            .collect(Collectors.toList());
        resp.setResult(result);
        return ApiResponse.success(resp);
    }

    private OcrHoldingCandidateResponse toCandidateResp(OcrHoldingCandidate c) {
        OcrHoldingCandidateResponse resp = new OcrHoldingCandidateResponse();
        resp.setFundCode(c.getFundCode());
        resp.setFundName(c.getFundName());
        resp.setShares(c.getShares());
        resp.setPurchaseAmount(c.getPurchaseAmount());
        resp.setConfidence(c.getConfidence());
        return resp;
    }
}
