package com.library.library.book.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUpdateBookRequest {
    private String title;
    private String authorName;
    private String type;
    private String status;

    @Positive
    private Double salePrice;

    @Positive
    private Double rentPrice;

    @Min(0)
    private Integer totalQuantity;
}
