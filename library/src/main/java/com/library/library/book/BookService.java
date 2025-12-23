package com.library.library.book;

import com.library.library.book.dto.*;
import com.library.library.rental.RentalRepo;
import com.library.library.sale.SaleRepo;
import com.library.library.user.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepo bookRepo;
    private final UserRepo userRepo;
    private final SaleRepo saleRepo;
    private final RentalRepo rentalRepo;

    public BookService(BookRepo bookRepo, UserRepo userRepo, SaleRepo saleRepo, RentalRepo rentalRepo) {
        this.bookRepo = bookRepo;
        this.userRepo = userRepo;
        this.saleRepo = saleRepo;
        this.rentalRepo = rentalRepo;
    }

    public BookResponse adminCreate(CreateBookRequest req, String adminUsername) {
        var creator = userRepo.findByUsername(adminUsername)
                .orElseThrow(() -> new IllegalStateException("admin user not found"));

        String title = req.getTitle() == null ? "" : req.getTitle().trim();
        String author = req.getAuthorName() == null ? "" : req.getAuthorName().trim();
        String typeStr = req.getType() == null ? "" : req.getType().trim();

        if (title.isEmpty()) throw new IllegalStateException("title is required");
        if (author.isEmpty()) throw new IllegalStateException("authorName is required");
        if (typeStr.isEmpty()) throw new IllegalStateException("type is required");
        if (bookRepo.findByTitle(title).isPresent()) throw new IllegalStateException("title already exists");

        BookType type = BookType.valueOf(typeStr.toUpperCase());

        if (type == BookType.SALE && req.getSalePrice() == null)
            throw new IllegalStateException("salePrice is required for SALE");

        if (type == BookType.RENT && req.getRentPrice() == null)
            throw new IllegalStateException("rentPrice is required for RENT");

        int qty = req.getQuantity() == null ? 0 : req.getQuantity();
        if (qty < 0) throw new IllegalStateException("quantity must be >= 0");

        Book b = Book.builder()
                .title(title)
                .authorName(author)
                .type(type)
                .status(BookStatus.APPROVED)
                .createdBy(creator)
                .salePrice(type == BookType.SALE ? req.getSalePrice() : null)
                .rentPrice(type == BookType.RENT ? req.getRentPrice() : null)
                .totalQuantity(qty)
                .availableQuantity(qty)
                .soldQuantity(0)
                .borrowedQuantity(0)
                .createdAtEpoch(System.currentTimeMillis())
                .build();

        b = bookRepo.save(b);
        return toResponse(b);
    }

    public BookHistoryResponse historyByTitle(String title) {
        var book = bookRepo.findByTitle(title)
                .orElseThrow(() -> new IllegalStateException("book not found"));

        long soldCount = saleRepo.countByBookTitle(book.getTitle());
        long rentedCount = rentalRepo.countByBookTitle(book.getTitle());

        Long lastRentedAt = rentalRepo.lastRentedAt(book.getTitle());
        Long lastReturnedAt = rentalRepo.lastReturnedAt(book.getTitle());

        return new BookHistoryResponse(
                book.getTitle(),
                book.getAuthorName(),
                book.getType() == null ? null : book.getType().name(),
                book.getStatus().name(),
                soldCount,
                rentedCount,
                lastRentedAt,
                lastReturnedAt
        );
    }

    public BookResponse authorSubmit(AuthorCreateBookRequest req, String username) {
        var creator = userRepo.findByUsername(username).orElseThrow();

        String title = req.getTitle() == null ? "" : req.getTitle().trim();
        String author = req.getAuthorName() == null ? "" : req.getAuthorName().trim();
        int qty = req.getQuantity() == null ? 0 : req.getQuantity();

        if (title.isEmpty()) throw new IllegalStateException("title is required");
        if (author.isEmpty()) throw new IllegalStateException("authorName is required");
        if (qty < 0) throw new IllegalStateException("quantity must be >= 0");
        if (bookRepo.findByTitle(title).isPresent()) throw new IllegalStateException("title already exists");

        Book b = Book.builder()
                .title(title)
                .authorName(author)
                .type(null)
                .status(BookStatus.PENDING)
                .createdBy(creator)
                .salePrice(null)
                .rentPrice(null)
                .totalQuantity(qty)
                .availableQuantity(qty)
                .soldQuantity(0)
                .borrowedQuantity(0)
                .createdAtEpoch(System.currentTimeMillis())
                .build();

        b = bookRepo.save(b);
        return toResponse(b);
    }

    public List<BookResponse> listPending() {
        return bookRepo.findAll().stream()
                .filter(b -> b.getStatus() == BookStatus.PENDING)
                .map(this::toResponse)
                .toList();
    }

    public BookResponse adminApprove(String title, AdminApproveBookRequest req) {
        var book = bookRepo.findByTitle(title).orElseThrow(() -> new IllegalStateException("book not found"));

        BookType type = BookType.valueOf(req.getType().trim().toUpperCase());

        if (type == BookType.SALE && req.getSalePrice() == null)
            throw new IllegalStateException("salePrice is required for SALE");

        if (type == BookType.RENT && req.getRentPrice() == null)
            throw new IllegalStateException("rentPrice is required for RENT");

        int qty = req.getQuantity() == null ? 0 : req.getQuantity();
        if (qty < 0) throw new IllegalStateException("quantity must be >= 0");

        book.setType(type);
        book.setStatus(BookStatus.APPROVED);
        book.setSalePrice(type == BookType.SALE ? req.getSalePrice() : null);
        book.setRentPrice(type == BookType.RENT ? req.getRentPrice() : null);

        book.setSoldQuantity(0);
        book.setBorrowedQuantity(0);
        book.setTotalQuantity(qty);
        book.setAvailableQuantity(qty);

        book = bookRepo.save(book);
        return toResponse(book);
    }

    public BookResponse adminUpdate(String currentTitle, AdminUpdateBookRequest req) {
        var book = bookRepo.findByTitle(currentTitle)
                .orElseThrow(() -> new IllegalStateException("book not found"));

        if (req.getTitle() != null && !req.getTitle().trim().isEmpty()) {
            String newTitle = req.getTitle().trim();
            if (!newTitle.equals(book.getTitle()) && bookRepo.findByTitle(newTitle).isPresent()) {
                throw new IllegalStateException("title already exists");
            }
            book.setTitle(newTitle);
        }

        if (req.getAuthorName() != null && !req.getAuthorName().trim().isEmpty()) {
            book.setAuthorName(req.getAuthorName().trim());
        }

        if (req.getStatus() != null && !req.getStatus().trim().isEmpty()) {
            book.setStatus(BookStatus.valueOf(req.getStatus().trim().toUpperCase()));
        }

        if (req.getType() != null && !req.getType().trim().isEmpty()) {
            book.setType(BookType.valueOf(req.getType().trim().toUpperCase()));
        }

        if (req.getSalePrice() != null) book.setSalePrice(req.getSalePrice());
        if (req.getRentPrice() != null) book.setRentPrice(req.getRentPrice());

        if (req.getTotalQuantity() != null) {
            book.setTotalQuantitySafely(req.getTotalQuantity());
        }

        book = bookRepo.save(book);
        return toResponse(book);
    }

    @Transactional
    public BookResponse purchase(String title, int quantity) {
        var book = bookRepo.findByTitle(title).orElseThrow(() -> new IllegalStateException("book not found"));
        book.purchase(quantity);
        return toResponse(book);
    }

    @Transactional
    public BookResponse borrow(String title, int quantity) {
        var book = bookRepo.findByTitle(title).orElseThrow(() -> new IllegalStateException("book not found"));
        book.borrow(quantity);
        return toResponse(book);
    }

    @Transactional
    public BookResponse returnBook(String title, int quantity) {
        var book = bookRepo.findByTitle(title).orElseThrow(() -> new IllegalStateException("book not found"));
        book.returnBorrowed(quantity);
        return toResponse(book);
    }

    public List<BookResponse> search(String q) {
        String query = q == null ? "" : q.trim();
        if (query.isEmpty()) return List.of();

        return bookRepo.search(query).stream()
                .map(this::toResponse)
                .toList();
    }


    private BookResponse toResponse(Book b) {
        return new BookResponse(
                b.getId(),
                b.getTitle(),
                b.getAuthorName(),
                b.getType() == null ? null : b.getType().name(),
                b.getStatus().name(),
                b.getCreatedBy().getUsername(),
                b.getSalePrice(),
                b.getRentPrice(),
                b.getTotalQuantity(),
                b.getAvailableQuantity(),
                b.getSoldQuantity(),
                b.getBorrowedQuantity(),
                b.getCreatedAtEpoch()
        );
    }
}
