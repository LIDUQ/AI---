package com.example.fund.shared.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * 简单分页结果模型。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    private long total;
    private int page;
    private int size;
    private List<T> list;

    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(0L, page, size, Collections.emptyList());
    }
}
