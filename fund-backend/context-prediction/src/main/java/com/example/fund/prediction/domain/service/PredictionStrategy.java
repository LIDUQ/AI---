package com.example.fund.prediction.domain.service;

import com.example.fund.prediction.domain.model.PredictionTask;

public interface PredictionStrategy {

    String getName();

    String predictSummary(PredictionTask task);
}
