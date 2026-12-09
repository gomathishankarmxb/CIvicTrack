package com.civictrack.web;

import com.civictrack.service.ReportService;
import com.civictrack.service.AnalyticsService;
import com.civictrack.service.ExpenseDashboardService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReportController {
    private final ReportService reports;
    private final AnalyticsService analytics;
    private final ExpenseDashboardService expenses;
    public ReportController(ReportService reports, AnalyticsService analytics, ExpenseDashboardService expenses) {
        this.reports = reports;
        this.analytics = analytics;
        this.expenses = expenses;
    }
    @GetMapping("/admin/reports") public String page(Model model) {
        model.addAttribute("charts", analytics.chartData());
        model.addAttribute("expenseSummary", expenses.summary());
        return "admin/reports";
    }
    @GetMapping("/admin/reports/assets.csv") public ResponseEntity<String> assets() { return download(reports.assetsCsv(), "civictrack-assets.csv"); }
    @GetMapping("/admin/reports/complaints.csv") public ResponseEntity<String> complaints() { return download(reports.complaintsCsv(), "civictrack-complaints.csv"); }
    @GetMapping("/admin/reports/maintenance.csv") public ResponseEntity<String> maintenance() { return download(reports.maintenanceCsv(), "civictrack-maintenance.csv"); }
    private ResponseEntity<String> download(String contents, String filename) {
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(contents);
    }
}
