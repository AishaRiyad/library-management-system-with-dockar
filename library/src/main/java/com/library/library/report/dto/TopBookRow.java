package com.library.library.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TopBookRow {
    private String title;
    private long count;
}
