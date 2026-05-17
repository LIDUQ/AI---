package com.example.fund.prediction.domain.service;

import com.example.fund.prediction.domain.model.PredictionTask;
import org.springframework.stereotype.Component;

@Component
public class MovingAverageStrategy implements PredictionStrategy {

    @Override
    public String getName() {
        return "movingAverage";
    }

    @Override
    public String predictSummary(PredictionTask task) {
        return "基于历史均值预测，未来" + task.getHorizonDays() + "天收益大概率围绕当前均值小幅波动（仅供参考）";
    }
}
