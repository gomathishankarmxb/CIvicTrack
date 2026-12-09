package com.civictrack.service;

import com.civictrack.domain.Asset;
import com.civictrack.domain.Complaint;
import com.civictrack.domain.MaintenanceRecord;
import com.civictrack.repository.AssetRepository;
import com.civictrack.repository.ComplaintRepository;
import com.civictrack.repository.MaintenanceRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReportService {
    private final AssetRepository assets;
    private final ComplaintRepository complaints;
    private final MaintenanceRecordRepository records;

    public ReportService(AssetRepository assets, ComplaintRepository complaints, MaintenanceRecordRepository records) {
        this.assets = assets;
        this.complaints = complaints;
        this.records = records;
    }

    @Transactional(readOnly = true)
    public String assetsCsv() {
        List<Asset> rows = assets.findByArchivedFalseOrderByNameAsc();
        return csv(List.of("Asset ID", "Name", "Category", "Location", "Condition", "Installation date", "Last maintenance", "Data note"), rows,
                a -> List.of(a.getAssetCode(), a.getName(), a.getCategory().getLabel(), a.getLocation(), a.getCondition().name(),
                        value(a.getInstallationDate()), value(a.getLastMaintenanceDate()), a.isDemoRecord() ? "Fictional demonstration data" : ""));
    }

    @Transactional(readOnly = true)
    public String complaintsCsv() {
        List<Complaint> rows = complaints.findAll();
        return csv(List.of("Complaint ID", "Reported at", "Category", "Severity", "Status", "Location", "Asset ID", "Reporter email", "Data note"), rows,
                c -> List.of(c.getComplaintCode(), value(c.getCreatedAt()), c.getCategory().getLabel(), c.getSeverity().name(),
                        c.getStatus().name(), c.getLocation(), c.getAsset() == null ? "" : c.getAsset().getAssetCode(),
                        c.getReporter().getEmail(), c.isDemoRecord() ? "Fictional demonstration data" : ""));
    }

    @Transactional(readOnly = true)
    public String maintenanceCsv() {
        List<MaintenanceRecord> rows = records.findAll();
        return csv(List.of("Asset ID", "Complaint ID", "Assigned worker", "Issue", "Repair performed", "Maintenance date", "Cost", "Verified"), rows,
                r -> List.of(r.getAsset().getAssetCode(), r.getComplaint().getComplaintCode(), r.getWorker().getFullName(),
                        r.getIssueDescription(), r.getRepairPerformed(), value(r.getMaintenanceDate()), r.getCost().toPlainString(),
                        r.isVerified() ? "Yes" : "Pending administrator verification"));
    }

    private <T> String csv(List<String> headers, List<T> rows, Function<T, List<String>> values) {
        StringBuilder out = new StringBuilder("\uFEFF");
        out.append(headers.stream().map(this::escape).collect(Collectors.joining(","))).append("\r\n");
        for (T row : rows) out.append(values.apply(row).stream().map(this::escape).collect(Collectors.joining(","))).append("\r\n");
        return out.toString();
    }
    private String escape(String value) {
        String safe = value == null ? "" : value;
        String formulaCandidate = safe.stripLeading();
        if (formulaCandidate.startsWith("=") || formulaCandidate.startsWith("+")
                || formulaCandidate.startsWith("-") || formulaCandidate.startsWith("@")) safe = "'" + safe;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
    private String value(Object item) { return item == null ? "" : item.toString(); }
}
