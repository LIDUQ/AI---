package com.example.fund.account.domain.repository;

import com.example.fund.account.domain.model.UserPreference;

import java.util.Optional;

public interface UserPreferenceRepository {

    Optional<UserPreference> findByUserId(Long userId);

    UserPreference save(UserPreference preference);
}
