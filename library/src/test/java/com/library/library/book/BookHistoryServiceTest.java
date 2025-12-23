package com.library.library.book;

import com.library.library.rental.RentalRepo;
import com.library.library.sale.SaleRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookHistoryServiceTest {

    @Mock private BookRepo bookRepo;
    @Mock private SaleRepo saleRepo;
    @Mock private RentalRepo rentalRepo;

    @InjectMocks private BookHistoryService historyService;

    @Test
    void byTitle_success() {
        Book b = new Book();
        b.setTitle("T");
        b.setAuthorName("A");
        b.setType(BookType.RENT);
        b.setStatus(BookStatus.APPROVED);

        when(bookRepo.findByTitle("T")).thenReturn(Optional.of(b));
        when(saleRepo.countByBookTitle("T")).thenReturn(2L);
        when(rentalRepo.countByBookTitle("T")).thenReturn(5L);
        when(rentalRepo.lastRentedAt("T")).thenReturn(111L);
        when(rentalRepo.lastReturnedAt("T")).thenReturn(222L);

        var res = historyService.byTitle("T");

        assertEquals("T", res.getTitle());
        assertEquals(2L, res.getSoldCount());
        assertEquals(5L, res.getRentedCount());
        assertEquals(111L, res.getLastRentedAtEpoch());
        assertEquals(222L, res.getLastReturnedAtEpoch());
    }

    @Test
    void byTitle_blank_throws() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> historyService.byTitle("  "));
        assertEquals("title is required", ex.getMessage());
    }
}
