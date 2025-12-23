package com.library.library.book;

import com.library.library.book.dto.BookHistoryResponse;
import com.library.library.rental.RentalRepo;
import com.library.library.sale.SaleRepo;
import org.springframework.stereotype.Service;

@Service
public class BookHistoryService {

    private final BookRepo bookRepo;
    private final SaleRepo saleRepo;
    private final RentalRepo rentalRepo;

    public BookHistoryService(BookRepo bookRepo, SaleRepo saleRepo, RentalRepo rentalRepo) {
        this.bookRepo = bookRepo;
        this.saleRepo = saleRepo;
        this.rentalRepo = rentalRepo;
    }

    public BookHistoryResponse byTitle(String title) {
        String t = title == null ? "" : title.trim();
        if (t.isEmpty()) throw new IllegalStateException("title is required");

        var book = bookRepo.findByTitle(t)
                .orElseThrow(() -> new IllegalStateException("book not found"));

        long soldCount = saleRepo.countByBookTitle(t);
        long rentedCount = rentalRepo.countByBookTitle(t);

        Long lastRentedAt = rentalRepo.lastRentedAt(t);
        Long lastReturnedAt = rentalRepo.lastReturnedAt(t);

        return new BookHistoryResponse(
                book.getTitle(),
                book.getAuthorName(),
                book.getType() == null ? null : book.getType().name(),
                book.getStatus() == null ? null : book.getStatus().name(),
                soldCount,
                rentedCount,
                lastRentedAt,
                lastReturnedAt
        );
    }
}
