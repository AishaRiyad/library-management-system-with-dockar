package com.library.library.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DeadStockRow {
    private String title;
    private long salesCount;
    private long rentalsCount;
    private long totalMoves;
}
