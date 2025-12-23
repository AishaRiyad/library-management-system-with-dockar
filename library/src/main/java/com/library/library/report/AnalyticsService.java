package com.library.library.report;

import com.library.library.book.BookRepo;
import com.library.library.report.dto.*;
import com.library.library.rental.RentalRepo;
import com.library.library.sale.SaleRepo;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AnalyticsService {

    private final SaleRepo saleRepo;
    private final RentalRepo rentalRepo;
    private final BookRepo bookRepo;

    public AnalyticsService(SaleRepo saleRepo, RentalRepo rentalRepo, BookRepo bookRepo) {
        this.saleRepo = saleRepo;
        this.rentalRepo = rentalRepo;
        this.bookRepo = bookRepo;
    }

    public List<TopBookRow> top5Sold(Long from, Long to) {
        var pageable = PageRequest.of(0, 5);

        List<TitleCountRow> rows = (from != null && to != null)
                ? saleRepo.topSoldBetween(from, to, pageable)
                : saleRepo.topSoldAll(pageable);

        return rows.stream()
                .map(r -> new TopBookRow(r.getTitle(), r.getCnt() == null ? 0 : r.getCnt()))
                .toList();
    }

    public List<TopBookRow> top5Rented(Long from, Long to) {
        var pageable = PageRequest.of(0, 5);

        List<TitleCountRow> rows = (from != null && to != null)
                ? rentalRepo.topRentedBetween(from, to, pageable)
                : rentalRepo.topRentedAll(pageable);

        return rows.stream()
                .map(r -> new TopBookRow(r.getTitle(), r.getCnt() == null ? 0 : r.getCnt()))
                .toList();
    }

    public List<DeadStockRow> deadStock(int limit) {
        int lim = Math.max(1, limit);

        var titles = bookRepo.findAllTitles();

        return titles.stream()
                .map(t -> {
                    long s = Optional.ofNullable(saleRepo.countByBookTitle(t)).orElse(0L);
                    long r = Optional.ofNullable(rentalRepo.countByBookTitle(t)).orElse(0L);
                    return new DeadStockRow(t, s, r, s + r);
                })
                .sorted(Comparator.comparingLong(DeadStockRow::getTotalMoves))
                .limit(lim)
                .toList();
    }

    public IncomeSplitResponse incomeSplit(long fromEpoch, long toEpoch) {
        double salesIncome = saleRepo.sumIncomeBetween(fromEpoch, toEpoch);
        double rentalsIncome = rentalRepo.sumIncomeBetween(fromEpoch, toEpoch);
        double total = salesIncome + rentalsIncome;

        double salesPercent = total == 0 ? 0 : (salesIncome / total) * 100.0;
        double rentalsPercent = total == 0 ? 0 : (rentalsIncome / total) * 100.0;

        return new IncomeSplitResponse(
                salesIncome,
                rentalsIncome,
                total,
                salesPercent,
                rentalsPercent
        );
    }
}
