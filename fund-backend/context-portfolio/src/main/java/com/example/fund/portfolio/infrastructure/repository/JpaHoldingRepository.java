package com.example.fund.portfolio.infrastructure.repository;

import com.example.fund.portfolio.domain.model.Holding;
import com.example.fund.portfolio.domain.model.HoldingStatus;
import com.example.fund.portfolio.domain.repository.HoldingRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 持仓仓储的 JPA 实现，默认用于非 mock 环境（dev/prod，H2/MySQL）。
 */
@Repository
@Profile("!mock")
@Transactional
public class JpaHoldingRepository implements HoldingRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Holding save(Holding holding) {
        if (holding.getId() == null) {
            entityManager.persist(holding);
            return holding;
        } else {
            return entityManager.merge(holding);
        }
    }

    @Override
    public Optional<Holding> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Holding.class, id));
    }

    @Override
    public void deleteById(Long id) {
        findById(id).ifPresent(h -> {
            h.setStatus(HoldingStatus.DELETED);
            entityManager.merge(h);
        });
    }

    @Override
    public List<Holding> findByAccountBookId(Long accountBookId, int page, int size) {
        return entityManager.createQuery("select h from Holding h where h.accountBookId = :bookId and h.status = :status order by h.id", Holding.class)
                .setParameter("bookId", accountBookId)
                .setParameter("status", HoldingStatus.ACTIVE)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public long countByAccountBookId(Long accountBookId) {
        Long count = entityManager.createQuery("select count(h) from Holding h where h.accountBookId = :bookId and h.status = :status", Long.class)
                .setParameter("bookId", accountBookId)
                .setParameter("status", HoldingStatus.ACTIVE)
                .getSingleResult();
        return count != null ? count : 0L;
    }

    @Override
    public List<Holding> findAllByAccountBookId(Long accountBookId) {
        return entityManager.createQuery("select h from Holding h where h.accountBookId = :bookId order by h.id", Holding.class)
                .setParameter("bookId", accountBookId)
                .getResultList();
    }

    @Override
    public List<Holding> findHistoryByAccountBookId(Long accountBookId) {
        return entityManager.createQuery("select h from Holding h where h.accountBookId = :bookId and (h.status = :redeemed or h.status = :deleted) order by h.id", Holding.class)
                .setParameter("bookId", accountBookId)
                .setParameter("redeemed", HoldingStatus.REDEEMED)
                .setParameter("deleted", HoldingStatus.DELETED)
                .getResultList();
    }
}
