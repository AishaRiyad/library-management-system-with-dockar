package com.library.library.book.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookHistoryResponse {
    private String title;
    private String authorName;
    private String type;
    private String status;

    private long soldCount;
    private long rentedCount;

    private Long lastRentedAtEpoch;
    private Long lastReturnedAtEpoch;
}
