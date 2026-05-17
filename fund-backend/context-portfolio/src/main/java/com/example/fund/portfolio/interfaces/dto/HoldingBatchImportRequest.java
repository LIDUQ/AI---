package com.example.fund.portfolio.interfaces.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 批量导入持仓的请求体，简化为一组单条持仓请求。
 */
@Data
public class HoldingBatchImportRequest {

    @NotNull
    private Long accountBookId;

    @Valid
    private List<HoldingCreateRequest> items;
}
