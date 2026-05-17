package com.example.fund.prediction.domain.repository;

import com.example.fund.prediction.domain.model.PredictionTask;

import java.util.Optional;

public interface PredictionTaskRepository {

    PredictionTask save(PredictionTask task);

    Optional<PredictionTask> findById(Long id);
}
