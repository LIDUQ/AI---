package com.example.fund.portfolio.domain.repository;

import com.example.fund.portfolio.domain.model.OcrJob;

import java.util.Optional;

public interface OcrJobRepository {

    OcrJob save(OcrJob job);

    Optional<OcrJob> findById(Long id);
}
