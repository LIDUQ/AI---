package com.example.fund.prediction.infrastructure.repository;

import com.example.fund.prediction.domain.model.PredictionTask;
import com.example.fund.prediction.domain.repository.PredictionTaskRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!mock")
@Transactional
public class JpaPredictionTaskRepository implements PredictionTaskRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public PredictionTask save(PredictionTask task) {
        if (task.getCreatedAt() == null) {
            task.setCreatedAt(LocalDateTime.now());
        }
        if (task.getId() == null) {
            entityManager.persist(task);
            return task;
        } else {
            return entityManager.merge(task);
        }
    }

    @Override
    public Optional<PredictionTask> findById(Long id) {
        return Optional.ofNullable(entityManager.find(PredictionTask.class, id));
    }
}
