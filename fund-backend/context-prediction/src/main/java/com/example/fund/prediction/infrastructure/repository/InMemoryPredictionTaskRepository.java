package com.example.fund.prediction.infrastructure.repository;

import com.example.fund.prediction.domain.model.PredictionTask;
import com.example.fund.prediction.domain.repository.PredictionTaskRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("mock")
public class InMemoryPredictionTaskRepository implements PredictionTaskRepository {

    private final Map<Long, PredictionTask> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public PredictionTask save(PredictionTask task) {
        if (task.getId() == null) {
            task.setId(idGenerator.getAndIncrement());
        }
        store.put(task.getId(), task);
        return task;
    }

    @Override
    public Optional<PredictionTask> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }
}
