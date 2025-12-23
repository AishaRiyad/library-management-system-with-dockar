package com.library.library.book;

import com.library.library.book.dto.AuthorCreateBookRequest;
import com.library.library.book.dto.BookResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/author/books")
public class AuthorBookController {

    private final BookService bookService;

    public AuthorBookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PreAuthorize("hasRole('AUTHOR')")
    @PostMapping
    public BookResponse submit(@Valid @RequestBody AuthorCreateBookRequest req, Authentication auth) {
        return bookService.authorSubmit(req, auth.getName());
    }
}
