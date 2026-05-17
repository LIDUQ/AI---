package com.example.fund.portfolio.interfaces.dto;

import lombok.Data;

import java.util.List;

@Data
public class OcrJobResponse {

    private Long jobId;
    private String status;
    private List<OcrHoldingCandidateResponse> result;
}
