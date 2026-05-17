package com.example.fund.funddata.application;

import com.example.fund.funddata.domain.model.Fund;
import com.example.fund.funddata.domain.model.MarketQuote;
import com.example.fund.funddata.domain.model.WatchlistItem;
import com.example.fund.funddata.domain.repository.FundRepository;
import com.example.fund.funddata.domain.repository.WatchlistRepository;
import com.example.fund.funddata.infrastructure.adapter.FundDataClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class FundQueryAppService {

    private static final Long DEMO_USER_ID = 1L;

    private final FundRepository fundRepository;
    private final WatchlistRepository watchlistRepository;
    private final FundDataClient fundDataClient;

    // 简单的内存搜索历史与热门搜索统计
    private final Map<Long, Deque<String>> searchHistoryStore = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> hotSearchCounter = new ConcurrentHashMap<>();

    public FundQueryAppService(FundRepository fundRepository,
                               WatchlistRepository watchlistRepository,
                               FundDataClient fundDataClient) {
        this.fundRepository = fundRepository;
        this.watchlistRepository = watchlistRepository;
        this.fundDataClient = fundDataClient;
    }

    @Cacheable(cacheNames = "fund_search", key = "#keyword + ':' + #limit")
    public List<Fund> search(String keyword, int limit) {
        List<Fund> list = fundRepository.search(keyword, limit);
        recordSearch(DEMO_USER_ID, keyword);
        return list;
    }

    @Cacheable(cacheNames = "fund_basic", key = "#code")
    public Optional<Fund> findByCode(String code) {
        return fundRepository.findByCode(code);
    }

    /**
     * 实时估值获取流程：
     * 1. 先走缓存（cacheNames=fund_realtime_quote，TTL 由 RedisCacheManager 控制）；
     * 2. 缓存 miss 时调用第三方数据源获取实时估值，并落库；
     * 3. 若外部数据源不可用，则回退到本地数据库中最新一条行情记录。
     */
    @Cacheable(cacheNames = "fund_realtime_quote", key = "#code")
    public Optional<MarketQuote> findLatestQuote(String code) {
        // 调用外部数据源获取实时估值
        MarketQuote realtime = fundDataClient.fetchRealtimeQuote(code);
        if (realtime != null) {
            // 确保基金代码写入
            realtime.setFundCode(code);
            // 写入/更新行情表
            fundRepository.saveLatestQuote(realtime);
            return Optional.of(realtime);
        }
        // 外部数据源不可用时，回退到本地历史行情
        return fundRepository.findLatestQuote(code);
    }

    public List<MarketQuote> history(String code, String period) {
        LocalDate from = null;
        if ("1w".equals(period)) {
            from = LocalDate.now().minusWeeks(1);
        } else if ("1m".equals(period)) {
            from = LocalDate.now().minusMonths(1);
        } else if ("3m".equals(period)) {
            from = LocalDate.now().minusMonths(3);
        } else if ("6m".equals(period)) {
            from = LocalDate.now().minusMonths(6);
        } else if ("1y".equals(period)) {
            from = LocalDate.now().minusYears(1);
        }
        return fundRepository.findHistory(code, from);
    }

    /**
     * 排行优先使用远程数据源（如天天基金），远程不可用或返回空时回退到本地仓储逻辑。
     */
    @Cacheable(cacheNames = "fund_rankings", key = "#type + ':' + #sortBy + ':' + #page + ':' + #size")
    public List<Fund> rankings(String type, String sortBy, int page, int size) {
        List<Fund> remote = fundDataClient.fetchRankings(type, sortBy, page, size);
        if (remote != null && !remote.isEmpty()) {
            return remote;
        }
        return fundRepository.findRankings(type, sortBy, page, size);
    }

    /**
     * 获取当前用户的搜索历史（按时间倒序）。
     */
    public List<String> listSearchHistory() {
        Deque<String> deque = searchHistoryStore.getOrDefault(DEMO_USER_ID, new ArrayDeque<>());
        return deque.stream().collect(Collectors.toList());
    }

    public void clearSearchHistory() {
        searchHistoryStore.remove(DEMO_USER_ID);
    }

    public List<String> listHotSearch(int limit) {
        return hotSearchCounter.entrySet().stream()
            .sorted((a, b) -> Integer.compare(b.getValue().get(), a.getValue().get()))
            .limit(limit)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }

    private void recordSearch(Long userId, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return;
        }
        Deque<String> deque = searchHistoryStore.computeIfAbsent(userId, k -> new ArrayDeque<>());
        deque.remove(keyword);
        deque.addFirst(keyword);
        while (deque.size() > 20) {
            deque.removeLast();
        }
        hotSearchCounter.computeIfAbsent(keyword, k -> new AtomicInteger(0)).incrementAndGet();
    }

    // ------- 自选基金 -------

    public List<WatchlistItem> listWatchlist() {
        return watchlistRepository.findByUserId(DEMO_USER_ID);
    }

    public WatchlistItem addToWatchlist(String fundCode) {
        Optional<WatchlistItem> existed = watchlistRepository.findByUserIdAndFundCode(DEMO_USER_ID, fundCode);
        if (existed.isPresent()) {
            return existed.get();
        }
        WatchlistItem item = new WatchlistItem();
        item.setUserId(DEMO_USER_ID);
        item.setFundCode(fundCode);
        fundRepository.findByCode(fundCode).ifPresent(f -> item.setFundName(f.getName()));
        return watchlistRepository.save(item);
    }

    public void removeFromWatchlist(String fundCode) {
        watchlistRepository.findByUserIdAndFundCode(DEMO_USER_ID, fundCode)
            .ifPresent(i -> watchlistRepository.deleteById(i.getId()));
    }

    /**
     * 定时任务可调用此方法刷新行情数据：从 FundDataClient 拉取热点基金列表，
     * 后续可扩展为写入数据库或缓存。
     */
    public void refreshMockData() {
        fundDataClient.fetchHotFunds();
    }
}
