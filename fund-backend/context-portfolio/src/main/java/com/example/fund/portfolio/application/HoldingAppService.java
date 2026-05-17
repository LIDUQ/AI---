package com.example.fund.portfolio.application;

import com.example.fund.portfolio.domain.model.Holding;
import com.example.fund.portfolio.domain.model.HoldingStatus;
import com.example.fund.portfolio.domain.model.OcrJob;
import com.example.fund.portfolio.domain.repository.HoldingRepository;
import com.example.fund.portfolio.domain.repository.OcrJobRepository;
import com.example.fund.shared.domain.DomainEventBus;
import com.example.fund.shared.domain.event.HoldingUpdatedEvent;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class HoldingAppService {

    private final HoldingRepository holdingRepository;
    private final OcrJobRepository ocrJobRepository;
    private final DomainEventBus eventBus;

    public HoldingAppService(HoldingRepository holdingRepository,
                             OcrJobRepository ocrJobRepository,
                             DomainEventBus eventBus) {
        this.holdingRepository = holdingRepository;
        this.ocrJobRepository = ocrJobRepository;
        this.eventBus = eventBus;
    }

    public Holding createHolding(Long accountBookId, String fundCode, String fundName,
                                 BigDecimal purchaseAmount, BigDecimal purchasePrice,
                                 BigDecimal shares, LocalDate purchaseDate,
                                 String platform, String category) {
        Holding holding = new Holding();
        holding.setAccountBookId(accountBookId);
        holding.setFundCode(fundCode);
        holding.setFundName(fundName);
        holding.setPurchaseAmount(purchaseAmount);
        holding.setPurchasePrice(purchasePrice);
        holding.setShares(shares);
        holding.setPurchaseDate(purchaseDate);
        holding.setPlatform(platform);
        holding.setCategory(category);
        holding.setStatus(HoldingStatus.ACTIVE);
        holding = holdingRepository.save(holding);
        eventBus.publish(new HoldingUpdatedEvent(holding.getId(), holding.getAccountBookId(),
            HoldingUpdatedEvent.ChangeType.CREATED));
        return holding;
    }

    public Holding updateHolding(Long id, BigDecimal purchaseAmount, BigDecimal purchasePrice,
                                 BigDecimal shares, LocalDate purchaseDate,
                                 String platform, String category) {
        Holding holding = holdingRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Holding not found"));
        holding.setPurchaseAmount(purchaseAmount);
        holding.setPurchasePrice(purchasePrice);
        holding.setShares(shares);
        holding.setPurchaseDate(purchaseDate);
        holding.setPlatform(platform);
        holding.setCategory(category);
        holding = holdingRepository.save(holding);
        eventBus.publish(new HoldingUpdatedEvent(holding.getId(), holding.getAccountBookId(),
            HoldingUpdatedEvent.ChangeType.UPDATED));
        return holding;
    }

    public void deleteHolding(Long id) {
        Holding holding = holdingRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Holding not found"));
        holdingRepository.deleteById(id);
        eventBus.publish(new HoldingUpdatedEvent(id, holding.getAccountBookId(),
            HoldingUpdatedEvent.ChangeType.DELETED));
    }

    public void restoreHolding(Long id) {
        Holding holding = holdingRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Holding not found"));
        holding.setStatus(HoldingStatus.ACTIVE);
        holdingRepository.save(holding);
        eventBus.publish(new HoldingUpdatedEvent(id, holding.getAccountBookId(),
            HoldingUpdatedEvent.ChangeType.RESTORED));
    }

    public List<Holding> listHoldings(Long accountBookId, int page, int size) {
        return holdingRepository.findByAccountBookId(accountBookId, page, size);
    }

    public long countHoldings(Long accountBookId) {
        return holdingRepository.countByAccountBookId(accountBookId);
    }

    public List<Holding> listHistoryHoldings(Long accountBookId) {
        return holdingRepository.findHistoryByAccountBookId(accountBookId);
    }

    public List<Holding> listAllHoldings(Long accountBookId) {
        return holdingRepository.findAllByAccountBookId(accountBookId);
    }

    /**
     * 模拟同步刷新持仓：这里只是发布 UPDATED 事件，方便后续监听扩展。
     */
    public int refreshHoldings(Long accountBookId) {
        List<Holding> all = holdingRepository.findAllByAccountBookId(accountBookId);
        for (Holding h : all) {
            eventBus.publish(new HoldingUpdatedEvent(h.getId(), h.getAccountBookId(),
                HoldingUpdatedEvent.ChangeType.UPDATED));
        }
        return all.size();
    }

    public OcrJob createOcrJob(String imageUrl) {
        OcrJob job = new OcrJob();
        job.setImageUrl(imageUrl);
        // InMemory 仓储中会填充模拟结果
        return ocrJobRepository.save(job);
    }

    public OcrJob getOcrJob(Long jobId) {
        return ocrJobRepository.findById(jobId)
            .orElseThrow(() -> new IllegalArgumentException("OCR job not found"));
    }
}
