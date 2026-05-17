package com.example.fund.portfolio.infrastructure.repository;

import com.example.fund.portfolio.domain.model.Holding;
import com.example.fund.portfolio.domain.model.HoldingStatus;
import com.example.fund.portfolio.domain.repository.HoldingRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("mock")
public class InMemoryHoldingRepository implements HoldingRepository {

    private final ConcurrentMap<Long, Holding> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Holding save(Holding holding) {
        if (holding.getId() == null) {
            holding.setId(idGenerator.getAndIncrement());
        }
        if (holding.getStatus() == null) {
            holding.setStatus(HoldingStatus.ACTIVE);
        }
        store.put(holding.getId(), holding);
        return holding;
    }

    @Override
    public Optional<Holding> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public void deleteById(Long id) {
        Holding holding = store.get(id);
        if (holding != null) {
            holding.setStatus(HoldingStatus.DELETED);
            store.put(id, holding);
        }
    }

    @Override
    public List<Holding> findByAccountBookId(Long accountBookId, int page, int size) {
        List<Holding> all = new ArrayList<>();
        for (Holding h : store.values()) {
            if (h.getAccountBookId().equals(accountBookId) && h.getStatus() == HoldingStatus.ACTIVE) {
                all.add(h);
            }
        }
        all.sort(Comparator.comparing(Holding::getId));
        int fromIndex = Math.max(0, (page - 1) * size);
        int toIndex = Math.min(all.size(), fromIndex + size);
        if (fromIndex >= all.size()) {
            return new ArrayList<>();
        }
        return all.subList(fromIndex, toIndex);
    }

    @Override
    public long countByAccountBookId(Long accountBookId) {
        return store.values().stream()
            .filter(h -> h.getAccountBookId().equals(accountBookId) && h.getStatus() == HoldingStatus.ACTIVE)
            .count();
    }

    @Override
    public List<Holding> findAllByAccountBookId(Long accountBookId) {
        List<Holding> all = new ArrayList<>();
        for (Holding h : store.values()) {
            if (h.getAccountBookId().equals(accountBookId)) {
                all.add(h);
            }
        }
        all.sort(Comparator.comparing(Holding::getId));
        return all;
    }

    @Override
    public List<Holding> findHistoryByAccountBookId(Long accountBookId) {
        List<Holding> history = new ArrayList<>();
        for (Holding h : store.values()) {
            if (h.getAccountBookId().equals(accountBookId)
                && (h.getStatus() == HoldingStatus.REDEEMED || h.getStatus() == HoldingStatus.DELETED)) {
                history.add(h);
            }
        }
        history.sort(Comparator.comparing(Holding::getId));
        return history;
    }
}
