package com.library.library.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class IncomeSplitResponse {
    private double salesIncome;
    private double rentalsIncome;
    private double totalIncome;

    private double salesPercent;
    private double rentalsPercent;
}
