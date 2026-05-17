package com.example.fund.funddata.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WatchlistItemResponse {

    private Long id;
    private String fundCode;
    private String fundName;
    private LocalDateTime addedAt;
}
