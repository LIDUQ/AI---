package com.example.fund.prediction.interfaces;

import com.example.fund.prediction.application.PredictionAppService;
import com.example.fund.prediction.domain.model.PredictionTask;
import com.example.fund.prediction.interfaces.dto.PredictionRequest;
import com.example.fund.prediction.interfaces.dto.PredictionTaskResponse;
import com.example.fund.shared.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/predictions")
public class PredictionController {

    private final PredictionAppService appService;

    public PredictionController(PredictionAppService appService) {
        this.appService = appService;
    }

    @PostMapping("/tasks")
    public ApiResponse<PredictionTaskResponse> submit(@RequestBody @Valid PredictionRequest request) {
        PredictionTask task = appService.submitTask(request.getFundCode(), request.getMethod(), request.getHorizonDays());
        return ApiResponse.success(toResponse(task));
    }

    @GetMapping("/tasks/{id}")
    public ApiResponse<PredictionTaskResponse> get(@PathVariable("id") Long id) {
        PredictionTask task = appService.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Prediction task not found"));
        return ApiResponse.success(toResponse(task));
    }

    private PredictionTaskResponse toResponse(PredictionTask task) {
        PredictionTaskResponse resp = new PredictionTaskResponse();
        resp.setId(task.getId());
        resp.setFundCode(task.getFundCode());
        resp.setMethod(task.getMethod());
        resp.setHorizonDays(task.getHorizonDays());
        resp.setStatus(task.getStatus());
        resp.setResultSummary(task.getResultSummary());
        resp.setCreatedAt(task.getCreatedAt());
        resp.setRiskWarning(appService.getRiskWarning());
        return resp;
    }
}
