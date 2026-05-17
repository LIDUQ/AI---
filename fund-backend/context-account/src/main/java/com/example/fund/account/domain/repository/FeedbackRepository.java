package com.example.fund.account.domain.repository;

import com.example.fund.account.domain.model.Feedback;

import java.util.List;

public interface FeedbackRepository {

    Feedback save(Feedback feedback);

    List<Feedback> findByUserId(Long userId);
}
