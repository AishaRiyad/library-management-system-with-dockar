package com.library.library.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class IncomeReportResponse {
    private long fromEpoch;
    private long toEpoch;

    private double salesIncome;
    private double rentalsIncome;
    private double totalIncome;

    private long salesCount;
    private long rentalsCount;
}
