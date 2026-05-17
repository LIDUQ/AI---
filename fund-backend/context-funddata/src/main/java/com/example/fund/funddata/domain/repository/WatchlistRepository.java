package com.example.fund.funddata.domain.repository;

import com.example.fund.funddata.domain.model.WatchlistItem;

import java.util.List;
import java.util.Optional;

public interface WatchlistRepository {

    List<WatchlistItem> findByUserId(Long userId);

    Optional<WatchlistItem> findByUserIdAndFundCode(Long userId, String fundCode);

    WatchlistItem save(WatchlistItem item);

    void deleteById(Long id);
}
