package com.example.fund.funddata.infrastructure.repository;

import com.example.fund.funddata.domain.model.WatchlistItem;
import com.example.fund.funddata.domain.repository.WatchlistRepository;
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
public class JpaWatchlistRepository implements WatchlistRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<WatchlistItem> findByUserId(Long userId) {
        return entityManager.createQuery("select w from WatchlistItem w where w.userId = :userId order by w.addedAt desc", WatchlistItem.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public Optional<WatchlistItem> findByUserIdAndFundCode(Long userId, String fundCode) {
        List<WatchlistItem> list = entityManager.createQuery("select w from WatchlistItem w where w.userId = :userId and w.fundCode = :code", WatchlistItem.class)
                .setParameter("userId", userId)
                .setParameter("code", fundCode)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public WatchlistItem save(WatchlistItem item) {
        if (item.getId() == null) {
            if (item.getAddedAt() == null) {
                item.setAddedAt(LocalDateTime.now());
            }
            entityManager.persist(item);
            return item;
        } else {
            return entityManager.merge(item);
        }
    }

    @Override
    public void deleteById(Long id) {
        WatchlistItem item = entityManager.find(WatchlistItem.class, id);
        if (item != null) {
            entityManager.remove(item);
        }
    }
}
