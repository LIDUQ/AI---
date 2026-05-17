package com.example.fund.account.infrastructure.repository;

import com.example.fund.account.domain.model.UserPreference;
import com.example.fund.account.domain.repository.UserPreferenceRepository;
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
public class JpaUserPreferenceRepository implements UserPreferenceRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<UserPreference> findByUserId(Long userId) {
        List<UserPreference> list = entityManager.createQuery("select p from UserPreference p where p.userId = :userId", UserPreference.class)
                .setParameter("userId", userId)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public UserPreference save(UserPreference preference) {
        if (preference.getId() == null) {
            entityManager.persist(preference);
            return preference;
        } else {
            return entityManager.merge(preference);
        }
    }
}
