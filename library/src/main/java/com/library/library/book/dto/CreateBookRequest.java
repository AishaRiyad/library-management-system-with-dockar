package com.library.library.book.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateBookRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String authorName;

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
