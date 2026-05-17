package com.example.fund.portfolio.domain.repository;

import com.example.fund.portfolio.domain.model.Holding;

import java.util.List;
import java.util.Optional;

public interface HoldingRepository {

    Holding save(Holding holding);

    Optional<Holding> findById(Long id);

    /**
     * 逻辑删除持仓，供历史记录恢复使用。
     */
    void deleteById(Long id);

    /**
     * 查询指定账本下的当前持仓（仅 ACTIVE 状态），支持简单分页。
     */
    List<Holding> findByAccountBookId(Long accountBookId, int page, int size);

    long countByAccountBookId(Long accountBookId);

    /**
     * 查询指定账本下的全部持仓（包含历史记录）。
     */
    List<Holding> findAllByAccountBookId(Long accountBookId);

    /**
     * 查询历史持仓（已赎回、已删除）。
     */
    List<Holding> findHistoryByAccountBookId(Long accountBookId);
}
