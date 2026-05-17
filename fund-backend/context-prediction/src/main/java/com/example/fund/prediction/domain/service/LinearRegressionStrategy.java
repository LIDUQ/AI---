package com.example.fund.prediction.domain.service;

import com.example.fund.prediction.domain.model.PredictionTask;
import org.springframework.stereotype.Component;

@Component
public class LinearRegressionStrategy implements PredictionStrategy {

    @Override
    public String getName() {
        return "linearRegression";
    }

    @Override
    public String predictSummary(PredictionTask task) {
        return "基于线性趋势预测，未来" + task.getHorizonDays() + "天预期波动温和，整体略偏正收益（仅供参考）";
    }
}
