package com.library.library.report;

import com.library.library.report.dto.IncomeReportResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/income")
    public IncomeReportResponse income(
            @RequestParam long fromEpoch,
            @RequestParam long toEpoch
    ) {
        return reportService.income(fromEpoch, toEpoch);
    }
}
