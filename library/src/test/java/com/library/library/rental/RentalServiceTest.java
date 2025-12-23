package com.library.library.rental;

import com.library.library.book.*;
import com.library.library.user.User;
import com.library.library.user.UserRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock private RentalRepo rentalRepo;
    @Mock private BookRepo bookRepo;
    @Mock private UserRepo userRepo;

    @InjectMocks private RentalService rentalService;

    @Test
    void rentByTitle_success_quantity2_creates2Rentals_updatesBook() {
        String title = "B";
        String username = "u";
        int qty = 2;

        Book book = new Book();
        book.setTitle(title);
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.RENT);
        book.setRentPrice(5.0);
        book.setAvailableQuantity(10);
        book.setBorrowedQuantity(1);

        User user = new User();
        user.setUsername(username);

        when(bookRepo.findByTitle(title)).thenReturn(Optional.of(book));
        when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));
        when(bookRepo.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));
        when(rentalRepo.save(any(Rental.class))).thenAnswer(i -> i.getArgument(0));

        Rental last = rentalService.rentByTitle(title, username, qty);

        assertNotNull(last);
        assertEquals(5.0, last.getRentPrice());
        assertFalse(last.getReturned());
        assertNotNull(last.getRentAtEpoch());

        assertEquals(8, book.getAvailableQuantity());
        assertEquals(3, book.getBorrowedQuantity());

        verify(rentalRepo, times(2)).save(any(Rental.class));
        verify(bookRepo).save(book);
    }

    @Test
    void rentByTitle_quantityZero_throws() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> rentalService.rentByTitle("B", "u", 0));
        assertEquals("quantity must be >= 1", ex.getMessage());
        verifyNoInteractions(bookRepo, userRepo, rentalRepo);
    }

    @Test
    void rentByTitle_bookNotFound_throws() {
        when(bookRepo.findByTitle("X")).thenReturn(Optional.empty());
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> rentalService.rentByTitle("X", "u", 1));
        assertEquals("book not found", ex.getMessage());
        verify(rentalRepo, never()).save(any());
    }

    @Test
    void rentByTitle_bookNotApproved_throws() {
        Book book = new Book();
        book.setTitle("X");
        book.setStatus(BookStatus.PENDING);
        book.setType(BookType.RENT);
        book.setRentPrice(5.0);
        book.setAvailableQuantity(10);

        when(bookRepo.findByTitle("X")).thenReturn(Optional.of(book));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> rentalService.rentByTitle("X", "u", 1));
        assertEquals("book not approved", ex.getMessage());
        verify(rentalRepo, never()).save(any());
        verify(bookRepo, never()).save(any());
    }

    @Test
    void rentByTitle_bookNotForRent_throws() {
        Book book = new Book();
        book.setTitle("X");
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.SALE);
        book.setRentPrice(5.0);
        book.setAvailableQuantity(10);

        when(bookRepo.findByTitle("X")).thenReturn(Optional.of(book));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> rentalService.rentByTitle("X", "u", 1));
        assertEquals("book is not for rent", ex.getMessage());
        verify(rentalRepo, never()).save(any());
        verify(bookRepo, never()).save(any());
    }

    @Test
    void rentByTitle_rentPriceMissing_throws() {
        Book book = new Book();
        book.setTitle("X");
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.RENT);
        book.setRentPrice(null);
        book.setAvailableQuantity(10);

        when(bookRepo.findByTitle("X")).thenReturn(Optional.of(book));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> rentalService.rentByTitle("X", "u", 1));
        assertEquals("rent price missing", ex.getMessage());
        verify(rentalRepo, never()).save(any());
        verify(bookRepo, never()).save(any());
    }

    @Test
    void rentByTitle_outOfStock_throws() {
        Book book = new Book();
        book.setTitle("X");
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.RENT);
        book.setRentPrice(5.0);
        book.setAvailableQuantity(1);

        when(bookRepo.findByTitle("X")).thenReturn(Optional.of(book));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> rentalService.rentByTitle("X", "u", 2));
        assertEquals("out of stock", ex.getMessage());
        verify(rentalRepo, never()).save(any());
        verify(bookRepo, never()).save(any());
    }

    @Test
    void returnByTitle_success_quantity2_marksReturned_updatesBook() {
        String title = "B";
        String username = "u";
        int qty = 2;

        Book book = new Book();
        book.setTitle(title);
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.RENT);
        book.setAvailableQuantity(3);
        book.setBorrowedQuantity(5);

        Rental r1 = new Rental(); r1.setReturned(false);
        Rental r2 = new Rental(); r2.setReturned(false);

        when(bookRepo.findByTitle(title)).thenReturn(Optional.of(book));
        when(rentalRepo.findActiveRentals(eq(username), eq(title), any())).thenReturn(List.of(r1, r2));
        when(rentalRepo.save(any(Rental.class))).thenAnswer(i -> i.getArgument(0));
        when(bookRepo.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));

        Rental last = rentalService.returnByTitle(title, username, qty);

        assertNotNull(last);
        assertTrue(r1.getReturned());
        assertTrue(r2.getReturned());
        assertNotNull(r1.getReturnAtEpoch());
        assertNotNull(r2.getReturnAtEpoch());

        assertEquals(5, book.getAvailableQuantity());
        assertEquals(3, book.getBorrowedQuantity());

        verify(rentalRepo, times(2)).save(any(Rental.class));
        verify(bookRepo).save(book);
    }

    @Test
    void returnByTitle_notEnoughActiveRentals_throws() {
        Book book = new Book();
        book.setTitle("B");
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.RENT);

        when(bookRepo.findByTitle("B")).thenReturn(Optional.of(book));
        when(rentalRepo.findActiveRentals(eq("u"), eq("B"), any())).thenReturn(List.of(new Rental()));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> rentalService.returnByTitle("B", "u", 2));

        assertEquals("not enough active rentals to return", ex.getMessage());
        verify(rentalRepo, never()).save(any());
        verify(bookRepo, never()).save(any());
    }

    @Test
    void returnByTitle_borrowedQuantityLessThanQty_throws() {
        Book book = new Book();
        book.setTitle("B");
        book.setStatus(BookStatus.APPROVED);
        book.setType(BookType.RENT);
        book.setAvailableQuantity(0);
        book.setBorrowedQuantity(1);

        Rental r1 = new Rental(); r1.setReturned(false);
        Rental r2 = new Rental(); r2.setReturned(false);

        when(bookRepo.findByTitle("B")).thenReturn(Optional.of(book));
        when(rentalRepo.findActiveRentals(eq("u"), eq("B"), any())).thenReturn(List.of(r1, r2));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> rentalService.returnByTitle("B", "u", 2));

        assertEquals("borrowedQuantity cannot be < quantity", ex.getMessage());
        verify(rentalRepo, never()).save(any());
        verify(bookRepo, never()).save(any());
    }
}
