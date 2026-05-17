package com.example.fund.prediction.application;

import com.example.fund.prediction.domain.model.PredictionTask;
import com.example.fund.prediction.domain.repository.PredictionTaskRepository;
import com.example.fund.prediction.domain.service.PredictionStrategy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PredictionAppService {

    private final PredictionTaskRepository repository;
    private final List<PredictionStrategy> strategies;

    private static final String RISK_WARNING = "预测结果仅供参考，不构成投资建议，基金投资有风险，入市需谨慎";

    public PredictionAppService(PredictionTaskRepository repository, List<PredictionStrategy> strategies) {
        this.repository = repository;
        this.strategies = strategies;
    }

    public PredictionTask submitTask(String fundCode, String method, int horizonDays) {
        PredictionTask task = new PredictionTask();
        task.setFundCode(fundCode);
        task.setMethod(method);
        task.setHorizonDays(horizonDays);
        task.setStatus("completed");
        task.setCreatedAt(LocalDateTime.now());

        PredictionStrategy strategy = strategies.stream()
            .filter(s -> s.getName().equalsIgnoreCase(method))
            .findFirst()
            .orElse(strategies.get(0));
        String summary = strategy.predictSummary(task) + "。" + RISK_WARNING;
        task.setResultSummary(summary);

        return repository.save(task);
    }

    public Optional<PredictionTask> findById(Long id) {
        return repository.findById(id);
    }

    public String getRiskWarning() {
        return RISK_WARNING;
    }
}
