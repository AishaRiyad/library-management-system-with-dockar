package com.library.library.book;

import com.library.library.book.dto.AdminApproveBookRequest;
import com.library.library.book.dto.AdminUpdateBookRequest;
import com.library.library.book.dto.BookResponse;
import com.library.library.book.dto.CreateBookRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/books")
public class AdminBookController {

    private final BookService bookService;

    public AdminBookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public BookResponse create(@Valid @RequestBody CreateBookRequest req, Authentication auth) {
        return bookService.adminCreate(req, auth.getName());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending")
    public List<BookResponse> pending() {
        return bookService.listPending();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{title}/approve")
    public BookResponse approve(@PathVariable String title, @Valid @RequestBody AdminApproveBookRequest req) {
        return bookService.adminApprove(title, req);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{title}")
    public BookResponse update(@PathVariable String title, @Valid @RequestBody AdminUpdateBookRequest req) {
        return bookService.adminUpdate(title, req);
    }
}
