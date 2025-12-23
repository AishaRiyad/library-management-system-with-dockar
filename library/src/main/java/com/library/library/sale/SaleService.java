package com.library.library.sale;

import com.library.library.book.BookStatus;
import com.library.library.book.BookType;
import com.library.library.book.BookRepo;
import com.library.library.user.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SaleService {

    private final SaleRepo saleRepo;
    private final BookRepo bookRepo;
    private final UserRepo userRepo;

    public SaleService(SaleRepo saleRepo, BookRepo bookRepo, UserRepo userRepo) {
        this.saleRepo = saleRepo;
        this.bookRepo = bookRepo;
        this.userRepo = userRepo;
    }

    @Transactional
    public Sale buyByTitle(String title, String username, int quantity) {
        if (quantity <= 0) throw new IllegalStateException("quantity must be >= 1");

        var book = bookRepo.findByTitle(title)
                .orElseThrow(() -> new IllegalStateException("book not found"));

        if (book.getStatus() != BookStatus.APPROVED) throw new IllegalStateException("book not approved");
        if (book.getType() != BookType.SALE) throw new IllegalStateException("book is not for sale");
        if (book.getSalePrice() == null) throw new IllegalStateException("sale price missing");

        Integer available = book.getAvailableQuantity();
        if (available == null || available < quantity) throw new IllegalStateException("out of stock");

        var user = userRepo.findByUsername(username).orElseThrow();

        Integer sold = book.getSoldQuantity() == null ? 0 : book.getSoldQuantity();

        book.setAvailableQuantity(available - quantity);
        book.setSoldQuantity(sold + quantity);
        bookRepo.save(book);

        Sale sale = Sale.builder()
                .book(book)
                .user(user)
                .amount(book.getSalePrice() * quantity)
                .createdAtEpoch(System.currentTimeMillis())
                .build();

        return saleRepo.save(sale);
    }
}
