package com.example.fund.funddata.infrastructure.repository;

import com.example.fund.funddata.domain.model.WatchlistItem;
import com.example.fund.funddata.domain.repository.WatchlistRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("mock")
public class InMemoryWatchlistRepository implements WatchlistRepository {

    private final ConcurrentMap<Long, WatchlistItem> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public List<WatchlistItem> findByUserId(Long userId) {
        List<WatchlistItem> list = new ArrayList<>();
        for (WatchlistItem item : store.values()) {
            if (item.getUserId().equals(userId)) {
                list.add(item);
            }
        }
        return list;
    }

    @Override
    public Optional<WatchlistItem> findByUserIdAndFundCode(Long userId, String fundCode) {
        return store.values().stream()
            .filter(i -> i.getUserId().equals(userId) && i.getFundCode().equals(fundCode))
            .findFirst();
    }

    @Override
    public WatchlistItem save(WatchlistItem item) {
        if (item.getId() == null) {
            item.setId(idGenerator.getAndIncrement());
            if (item.getAddedAt() == null) {
                item.setAddedAt(LocalDateTime.now());
            }
        }
        store.put(item.getId(), item);
        return item;
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
