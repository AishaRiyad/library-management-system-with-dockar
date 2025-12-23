package com.library.library.report;

import com.library.library.report.dto.DeadStockRow;
import com.library.library.report.dto.IncomeSplitResponse;
import com.library.library.report.dto.TopBookRow;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/top-sold")
    public List<TopBookRow> topSold(
            @RequestParam(required = false) Long fromEpoch,
            @RequestParam(required = false) Long toEpoch
    ) {
        return analyticsService.top5Sold(fromEpoch, toEpoch);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/top-rented")
    public List<TopBookRow> topRented(
            @RequestParam(required = false) Long fromEpoch,
            @RequestParam(required = false) Long toEpoch
    ) {
        return analyticsService.top5Rented(fromEpoch, toEpoch);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/dead-stock")
    public List<DeadStockRow> deadStock(@RequestParam(defaultValue = "5") int limit) {
        return analyticsService.deadStock(limit);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/income-split")
    public IncomeSplitResponse incomeSplit(@RequestParam long fromEpoch, @RequestParam long toEpoch) {
        return analyticsService.incomeSplit(fromEpoch, toEpoch);
    }
}
