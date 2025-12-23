package com.library.library.book.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminApproveBookRequest {

    @NotBlank
    private String type;

    @Positive
    private Double salePrice;

    @Positive
    private Double rentPrice;

    @NotNull
    @Min(1)
    private Integer quantity;
}
