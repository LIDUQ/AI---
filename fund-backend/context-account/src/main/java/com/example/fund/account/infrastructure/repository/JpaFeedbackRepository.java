package com.example.fund.account.infrastructure.repository;

import com.example.fund.account.domain.model.Feedback;
import com.example.fund.account.domain.repository.FeedbackRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("!mock")
@Transactional
public class JpaFeedbackRepository implements FeedbackRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Feedback save(Feedback feedback) {
        if (feedback.getId() == null) {
            entityManager.persist(feedback);
            return feedback;
        } else {
            return entityManager.merge(feedback);
        }
    }

    @Override
    public List<Feedback> findByUserId(Long userId) {
        return entityManager.createQuery("select f from Feedback f where f.userId = :userId order by f.createdAt desc", Feedback.class)
                .setParameter("userId", userId)
                .getResultList();
    }
}
