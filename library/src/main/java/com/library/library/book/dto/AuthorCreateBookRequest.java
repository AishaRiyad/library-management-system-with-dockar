package com.library.library.book.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthorCreateBookRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String authorName;

    @NotNull
    @Min(1)
    private Integer quantity;
}
