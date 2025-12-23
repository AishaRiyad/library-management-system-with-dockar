package com.library.library.report;

import com.library.library.book.BookRepo;
import com.library.library.report.dto.TitleCountRow;
import com.library.library.rental.RentalRepo;
import com.library.library.sale.SaleRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock private SaleRepo saleRepo;
    @Mock private RentalRepo rentalRepo;
    @Mock private BookRepo bookRepo;

    @InjectMocks private AnalyticsService analyticsService;

    static TitleCountRow row(String title, Long cnt) {
        return new TitleCountRow() {
            @Override public String getTitle() { return title; }
            @Override public Long getCnt() { return cnt; }
        };
    }

    @Test
    void top5Sold_allTime() {
        when(saleRepo.topSoldAll(any(Pageable.class))).thenReturn(List.of(row("A", 3L), row("B", 1L)));

        var res = analyticsService.top5Sold(null, null);

        assertEquals(2, res.size());
        assertEquals("A", res.get(0).getTitle());
        assertEquals(3, res.get(0).getCount());
    }

    @Test
    void top5Rented_between() {
        when(rentalRepo.topRentedBetween(eq(10L), eq(20L), any(Pageable.class)))
                .thenReturn(List.of(row("X", 7L)));

        var res = analyticsService.top5Rented(10L, 20L);

        assertEquals(1, res.size());
        assertEquals("X", res.get(0).getTitle());
        assertEquals(7, res.get(0).getCount());
    }

    @Test
    void deadStock_sortedByMovesAscending() {
        when(bookRepo.findAllTitles()).thenReturn(List.of("A", "B"));
        when(saleRepo.countByBookTitle("A")).thenReturn(10L);
        when(rentalRepo.countByBookTitle("A")).thenReturn(0L);
        when(saleRepo.countByBookTitle("B")).thenReturn(1L);
        when(rentalRepo.countByBookTitle("B")).thenReturn(1L);

        var res = analyticsService.deadStock(5);

        assertEquals(2, res.size());
        assertEquals("B", res.get(0).getTitle()); // moves=2
        assertEquals("A", res.get(1).getTitle()); // moves=10
    }

    @Test
    void incomeSplit_zeroTotal() {
        when(saleRepo.sumIncomeBetween(1L, 2L)).thenReturn(0.0);
        when(rentalRepo.sumIncomeBetween(1L, 2L)).thenReturn(0.0);

        var res = analyticsService.incomeSplit(1L, 2L);

        assertEquals(0.0, res.getTotalIncome());
        assertEquals(0.0, res.getSalesPercent());
        assertEquals(0.0, res.getRentalsPercent());
    }

    @Test
    void incomeSplit_percentages() {
        when(saleRepo.sumIncomeBetween(1L, 2L)).thenReturn(30.0);
        when(rentalRepo.sumIncomeBetween(1L, 2L)).thenReturn(70.0);

        var res = analyticsService.incomeSplit(1L, 2L);

        assertEquals(100.0, res.getTotalIncome());
        assertEquals(30.0, res.getSalesPercent(), 0.0001);
        assertEquals(70.0, res.getRentalsPercent(), 0.0001);
    }
}
