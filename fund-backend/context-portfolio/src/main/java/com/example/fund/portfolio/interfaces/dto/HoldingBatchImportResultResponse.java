package com.example.fund.portfolio.interfaces.dto;

import lombok.Data;

/**
 * 批量导入结果简单统计。
 */
@Data
public class HoldingBatchImportResultResponse {

    private int total;
    private int success;
    private int failed;
}
