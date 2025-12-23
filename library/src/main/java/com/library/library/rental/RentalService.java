package com.library.library.rental;

import com.library.library.book.BookRepo;
import com.library.library.book.BookStatus;
import com.library.library.book.BookType;
import com.library.library.user.UserRepo;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RentalService {

    private final RentalRepo rentalRepo;
    private final BookRepo bookRepo;
    private final UserRepo userRepo;

    public RentalService(RentalRepo rentalRepo, BookRepo bookRepo, UserRepo userRepo) {
        this.rentalRepo = rentalRepo;
        this.bookRepo = bookRepo;
        this.userRepo = userRepo;
    }

    @Transactional
    public Rental rentByTitle(String title, String username, int quantity) {
        if (quantity <= 0) throw new IllegalStateException("quantity must be >= 1");

        var book = bookRepo.findByTitle(title)
                .orElseThrow(() -> new IllegalStateException("book not found"));

        if (book.getStatus() != BookStatus.APPROVED) throw new IllegalStateException("book not approved");
        if (book.getType() != BookType.RENT) throw new IllegalStateException("book is not for rent");
        if (book.getRentPrice() == null) throw new IllegalStateException("rent price missing");

        Integer available = book.getAvailableQuantity();
        if (available == null || available < quantity) throw new IllegalStateException("out of stock");

        var user = userRepo.findByUsername(username).orElseThrow();

        Integer borrowed = book.getBorrowedQuantity() == null ? 0 : book.getBorrowedQuantity();

        book.setAvailableQuantity(available - quantity);
        book.setBorrowedQuantity(borrowed + quantity);
        bookRepo.save(book);

        Rental last = null;
        for (int i = 0; i < quantity; i++) {
            Rental r = Rental.builder()
                    .book(book)
                    .user(user)
                    .rentPrice(book.getRentPrice())
                    .rentAtEpoch(System.currentTimeMillis())
                    .returned(false)
                    .build();
            last = rentalRepo.save(r);
        }

        return last;
    }

    @Transactional
    public Rental returnByTitle(String title, String username, int quantity) {
        if (quantity <= 0) throw new IllegalStateException("quantity must be >= 1");

        var book = bookRepo.findByTitle(title)
                .orElseThrow(() -> new IllegalStateException("book not found"));

        if (book.getStatus() != BookStatus.APPROVED) throw new IllegalStateException("book not approved");
        if (book.getType() != BookType.RENT) throw new IllegalStateException("book is not for rent");

        var active = rentalRepo.findActiveRentals(username, title, PageRequest.of(0, quantity));
        if (active.size() < quantity) throw new IllegalStateException("not enough active rentals to return");

        Integer available = book.getAvailableQuantity() == null ? 0 : book.getAvailableQuantity();
        Integer borrowed = book.getBorrowedQuantity() == null ? 0 : book.getBorrowedQuantity();
        if (borrowed < quantity) throw new IllegalStateException("borrowedQuantity cannot be < quantity");

        long now = System.currentTimeMillis();

        Rental last = null;
        for (Rental r : active) {
            r.setReturned(true);
            r.setReturnAtEpoch(now);
            last = rentalRepo.save(r);
        }

        book.setAvailableQuantity(available + quantity);
        book.setBorrowedQuantity(borrowed - quantity);
        bookRepo.save(book);

        return last;
    }
}
