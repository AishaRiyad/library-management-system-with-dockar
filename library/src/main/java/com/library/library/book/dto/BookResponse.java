package com.library.library.book.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookResponse {
    private Long id;
    private String title;
    private String authorName;
    private String type;
    private String status;
    private String createdByUsername;
    private Double salePrice;
    private Double rentPrice;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private Integer soldQuantity;
    private Integer borrowedQuantity;
    private Long createdAtEpoch;
}
