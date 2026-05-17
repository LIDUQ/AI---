package com.example.fund.account.infrastructure.repository;

import com.example.fund.account.domain.model.Feedback;
import com.example.fund.account.domain.repository.FeedbackRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("mock")
public class InMemoryFeedbackRepository implements FeedbackRepository {

    private final List<Feedback> store = new CopyOnWriteArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Feedback save(Feedback feedback) {
        if (feedback.getId() == null) {
            feedback.setId(idGenerator.getAndIncrement());
        }
        store.add(feedback);
        return feedback;
    }

    @Override
    public List<Feedback> findByUserId(Long userId) {
        List<Feedback> list = new ArrayList<>();
        for (Feedback f : store) {
            if (f.getUserId().equals(userId)) {
                list.add(f);
            }
        }
        return list;
    }
}
