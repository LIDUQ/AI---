package com.example.fund.portfolio.domain.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OcrJob {

    private Long id;
    private String imageUrl;
    private OcrJobStatus status;
    private List<OcrHoldingCandidate> candidates = new ArrayList<>();
}
