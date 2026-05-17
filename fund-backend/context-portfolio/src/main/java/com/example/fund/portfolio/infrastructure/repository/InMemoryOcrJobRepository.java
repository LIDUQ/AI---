package com.example.fund.portfolio.infrastructure.repository;

import com.example.fund.portfolio.domain.model.OcrHoldingCandidate;
import com.example.fund.portfolio.domain.model.OcrJob;
import com.example.fund.portfolio.domain.model.OcrJobStatus;
import com.example.fund.portfolio.domain.repository.OcrJobRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryOcrJobRepository implements OcrJobRepository {

    private final ConcurrentMap<Long, OcrJob> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public OcrJob save(OcrJob job) {
        if (job.getId() == null) {
            job.setId(idGenerator.getAndIncrement());
        }
        // 简化：创建任务时直接生成一个模拟识别结果
        if (job.getStatus() == null) {
            job.setStatus(OcrJobStatus.SUCCESS);
            List<OcrHoldingCandidate> list = new ArrayList<>();
            OcrHoldingCandidate c = new OcrHoldingCandidate();
            c.setFundCode("001186");
            c.setFundName("前海开源沪港深优势精选混合A");
            c.setShares(new BigDecimal("8000"));
            c.setPurchaseAmount(new BigDecimal("10000"));
            c.setConfidence(0.95);
            list.add(c);
            job.setCandidates(list);
        }
        store.put(job.getId(), job);
        return job;
    }

    @Override
    public Optional<OcrJob> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }
}
