package com.library.library.book;

import com.library.library.book.dto.BookResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookSearchController {

    private final BookService bookService;

    public BookSearchController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/search")
    public List<BookResponse> search(@RequestParam String q) {
        return bookService.search(q);
    }
}
