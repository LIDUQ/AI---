package com.example.fund.account.infrastructure.repository;

import com.example.fund.account.domain.model.UserPreference;
import com.example.fund.account.domain.repository.UserPreferenceRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
@Profile("mock")
public class InMemoryUserPreferenceRepository implements UserPreferenceRepository {

    private final ConcurrentMap<Long, UserPreference> store = new ConcurrentHashMap<>();

    @Override
    public Optional<UserPreference> findByUserId(Long userId) {
        return Optional.ofNullable(store.get(userId));
    }

    @Override
    public UserPreference save(UserPreference preference) {
        store.put(preference.getUserId(), preference);
        return preference;
    }
}
