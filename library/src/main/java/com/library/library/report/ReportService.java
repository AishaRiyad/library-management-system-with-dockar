package com.library.library.report;

import com.library.library.rental.RentalRepo;
import com.library.library.report.dto.IncomeReportResponse;
import com.library.library.sale.SaleRepo;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final SaleRepo saleRepo;
    private final RentalRepo rentalRepo;

    public ReportService(SaleRepo saleRepo, RentalRepo rentalRepo) {
        this.saleRepo = saleRepo;
        this.rentalRepo = rentalRepo;
    }

    public IncomeReportResponse income(long fromEpoch, long toEpoch) {
        if (fromEpoch <= 0 || toEpoch <= 0) throw new IllegalStateException("fromEpoch and toEpoch are required");
        if (fromEpoch > toEpoch) throw new IllegalStateException("fromEpoch must be <= toEpoch");

        double salesIncome = saleRepo.sumIncomeBetween(fromEpoch, toEpoch);
        double rentalsIncome = rentalRepo.sumIncomeBetween(fromEpoch, toEpoch);

        long salesCount = saleRepo.countBetween(fromEpoch, toEpoch);
        long rentalsCount = rentalRepo.countBetween(fromEpoch, toEpoch);

        return new IncomeReportResponse(
                fromEpoch,
                toEpoch,
                salesIncome,
                rentalsIncome,
                salesIncome + rentalsIncome,
                salesCount,
                rentalsCount
        );
    }
}
