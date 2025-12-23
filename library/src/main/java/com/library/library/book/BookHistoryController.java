package com.library.library.book;

import com.library.library.book.dto.BookHistoryResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookHistoryController {

    private final BookHistoryService historyService;

    public BookHistoryController(BookHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/{title}/history")
    public BookHistoryResponse history(@PathVariable String title) {
        return historyService.byTitle(title);
    }
}
