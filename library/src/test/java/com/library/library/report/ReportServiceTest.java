package com.library.library.report;

import com.library.library.rental.RentalRepo;
import com.library.library.sale.SaleRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock private SaleRepo saleRepo;
    @Mock private RentalRepo rentalRepo;

    @InjectMocks private ReportService reportService;

    @Test
    void income_success() {
        long from = 1000L, to = 2000L;

        when(saleRepo.sumIncomeBetween(from, to)).thenReturn(50.0);
        when(rentalRepo.sumIncomeBetween(from, to)).thenReturn(20.0);
        when(saleRepo.countBetween(from, to)).thenReturn(5L);
        when(rentalRepo.countBetween(from, to)).thenReturn(2L);

        var res = reportService.income(from, to);

        assertEquals(70.0, res.getTotalIncome());
        assertEquals(5L, res.getSalesCount());
        assertEquals(2L, res.getRentalsCount());
    }

    @Test
    void income_missingEpochs_throws() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> reportService.income(0, 10));
        assertEquals("fromEpoch and toEpoch are required", ex.getMessage());
    }

    @Test
    void income_fromGreaterThanTo_throws() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> reportService.income(20, 10));
        assertEquals("fromEpoch must be <= toEpoch", ex.getMessage());
    }
}
