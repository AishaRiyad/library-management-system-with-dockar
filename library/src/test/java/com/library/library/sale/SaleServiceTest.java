package com.library.library.sale;

import com.library.library.book.Book;
import com.library.library.book.BookRepo;
import com.library.library.book.BookStatus;
import com.library.library.book.BookType;
import com.library.library.user.User;
import com.library.library.user.UserRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock private SaleRepo saleRepo;
    @Mock private BookRepo bookRepo;
    @Mock private UserRepo userRepo;

    @InjectMocks private SaleService saleService;

    @Test
    void buyByTitle_success_updatesBookAndCreatesSale() {
        String title = "Robin Hood";
        String username = "admin";
        int qty = 2;

        Book book = new Book();
        book.setTitle(title);
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.SALE);
        book.setSalePrice(10.0);
        book.setAvailableQuantity(5);
        book.setSoldQuantity(1);

        User user = new User();
        user.setUsername(username);

        when(bookRepo.findByTitle(title)).thenReturn(Optional.of(book));
        when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));
        when(bookRepo.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));
        when(saleRepo.save(any(Sale.class))).thenAnswer(i -> i.getArgument(0));

        Sale sale = saleService.buyByTitle(title, username, qty);

        assertNotNull(sale);
        assertEquals(20.0, sale.getAmount());
        assertEquals(book, sale.getBook());
        assertEquals(user, sale.getUser());
        assertNotNull(sale.getCreatedAtEpoch());

        assertEquals(3, book.getAvailableQuantity());
        assertEquals(3, book.getSoldQuantity());

        verify(bookRepo).save(book);
        verify(saleRepo).save(any(Sale.class));
    }

    @Test
    void buyByTitle_quantityZero_throws() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> saleService.buyByTitle("Any", "u", 0));
        assertEquals("quantity must be >= 1", ex.getMessage());

        verifyNoInteractions(bookRepo, userRepo, saleRepo);
    }

    @Test
    void buyByTitle_quantityNegative_throws() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> saleService.buyByTitle("Any", "u", -5));
        assertEquals("quantity must be >= 1", ex.getMessage());

        verifyNoInteractions(bookRepo, userRepo, saleRepo);
    }

    @Test
    void buyByTitle_bookNotFound_throws() {
        when(bookRepo.findByTitle("X")).thenReturn(Optional.empty());

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> saleService.buyByTitle("X", "u", 1));

        assertEquals("book not found", ex.getMessage());
        verify(bookRepo, never()).save(any());
        verify(saleRepo, never()).save(any());
    }

    @Test
    void buyByTitle_bookNotApproved_throws() {
        Book book = new Book();
        book.setTitle("X");
        book.setStatus(BookStatus.PENDING);
        book.setType(BookType.SALE);
        book.setSalePrice(10.0);
        book.setAvailableQuantity(10);

        when(bookRepo.findByTitle("X")).thenReturn(Optional.of(book));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> saleService.buyByTitle("X", "u", 1));

        assertEquals("book not approved", ex.getMessage());
        verify(bookRepo, never()).save(any());
        verify(saleRepo, never()).save(any());
    }

    @Test
    void buyByTitle_bookNotForSale_throws() {
        Book book = new Book();
        book.setTitle("X");
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.RENT);
        book.setSalePrice(10.0); // حتى لو موجودة
        book.setAvailableQuantity(10);

        when(bookRepo.findByTitle("X")).thenReturn(Optional.of(book));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> saleService.buyByTitle("X", "u", 1));

        assertEquals("book is not for sale", ex.getMessage());
        verify(bookRepo, never()).save(any());
        verify(saleRepo, never()).save(any());
    }

    @Test
    void buyByTitle_salePriceMissing_throws() {
        Book book = new Book();
        book.setTitle("X");
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.SALE);
        book.setSalePrice(null);
        book.setAvailableQuantity(10);

        when(bookRepo.findByTitle("X")).thenReturn(Optional.of(book));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> saleService.buyByTitle("X", "u", 1));

        assertEquals("sale price missing", ex.getMessage());
        verify(bookRepo, never()).save(any());
        verify(saleRepo, never()).save(any());
    }

    @Test
    void buyByTitle_outOfStock_throws() {
        Book book = new Book();
        book.setTitle("X");
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.SALE);
        book.setSalePrice(10.0);
        book.setAvailableQuantity(1);

        when(bookRepo.findByTitle("X")).thenReturn(Optional.of(book));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> saleService.buyByTitle("X", "u", 2));

        assertEquals("out of stock", ex.getMessage());
        verify(bookRepo, never()).save(any());
        verify(saleRepo, never()).save(any());
    }

    @Test
    void buyByTitle_userNotFound_throws() {
        String title = "Robin Hood";
        String username = "missing-user";

        Book book = new Book();
        book.setTitle(title);
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.SALE);
        book.setSalePrice(10.0);
        book.setAvailableQuantity(5);
        book.setSoldQuantity(0);

        when(bookRepo.findByTitle(title)).thenReturn(Optional.of(book));
        when(userRepo.findByUsername(username)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> saleService.buyByTitle(title, username, 1));

        // مهم: لازم ما يصير أي تحديث/بيع إذا اليوزر مش موجود
        verify(bookRepo, never()).save(any());
        verify(saleRepo, never()).save(any());
    }

    @Test
    void buyByTitle_nullSoldQuantity_treatedAsZero() {
        String title = "T";
        String username = "u";
        int qty = 3;

        Book book = new Book();
        book.setTitle(title);
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.SALE);
        book.setSalePrice(2.0);
        book.setAvailableQuantity(10);
        book.setSoldQuantity(null); // مهم

        User user = new User();
        user.setUsername(username);

        when(bookRepo.findByTitle(title)).thenReturn(Optional.of(book));
        when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));
        when(bookRepo.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));
        when(saleRepo.save(any(Sale.class))).thenAnswer(i -> i.getArgument(0));

        Sale sale = saleService.buyByTitle(title, username, qty);

        assertNotNull(sale);
        assertEquals(6.0, sale.getAmount());
        assertEquals(7, book.getAvailableQuantity());
        assertEquals(3, book.getSoldQuantity()); // كانت null صارت 3

        verify(bookRepo).save(book);
        verify(saleRepo).save(any(Sale.class));
    }

    @Test
    void buyByTitle_availableQuantityNull_shouldThrowOutOfStock() {
        Book book = new Book();
        book.setTitle("X");
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.SALE);
        book.setSalePrice(10.0);
        book.setAvailableQuantity(null);

        when(bookRepo.findByTitle("X")).thenReturn(Optional.of(book));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> saleService.buyByTitle("X", "u", 1));

        assertEquals("out of stock", ex.getMessage());
        verify(bookRepo, never()).save(any());
        verify(saleRepo, never()).save(any());
    }
}
