package com.example.fund.account.infrastructure.repository;

import com.example.fund.account.domain.model.AccountBook;
import com.example.fund.account.domain.repository.AccountBookRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 基于 JPA 的账本仓储实现，应用于非 mock 环境（dev/prod）。
 */
@Repository
@Profile("!mock")
@Transactional
public class JpaAccountBookRepository implements AccountBookRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<AccountBook> findByUserId(Long userId) {
        return entityManager.createQuery("select a from AccountBook a where a.userId = :userId", AccountBook.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public Optional<AccountBook> findById(Long id) {
        return Optional.ofNullable(entityManager.find(AccountBook.class, id));
    }

    @Override
    public AccountBook save(AccountBook accountBook) {
        if (accountBook.getId() == null) {
            entityManager.persist(accountBook);
            return accountBook;
        } else {
            return entityManager.merge(accountBook);
        }
    }

    @Override
    public void deleteById(Long id) {
        findById(id).ifPresent(entityManager::remove);
    }
}
