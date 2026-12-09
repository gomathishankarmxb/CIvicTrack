package com.civictrack.service;

import com.civictrack.domain.AssetCategory;
import com.civictrack.domain.AssetCondition;
import com.civictrack.domain.ComplaintStatus;
import com.civictrack.repository.AssetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AnalyticsService {
    private final ComplaintService complaints;
    private final AssetRepository assets;
    private final ExpenseDashboardService expenses;

    public AnalyticsService(ComplaintService complaints, AssetRepository assets, ExpenseDashboardService expenses) {
        this.complaints = complaints;
        this.assets = assets;
        this.expenses = expenses;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> chartData() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("complaintsByCategory", chart(complaints.byCategory(), row -> ((AssetCategory) row[0]).getLabel()));
        data.put("complaintsByStatus", chart(complaints.byStatus(), row -> title(((ComplaintStatus) row[0]).name())));
        data.put("assetConditions", chart(assets.countByCondition(), row -> title(((AssetCondition) row[0]).name())));
        data.put("monthlyComplaints", monthlyComplaints());
        data.putAll(expenses.chartData());
        return data;
    }

    private Map<String, Object> chart(List<Object[]> rows, java.util.function.Function<Object[], String> label) {
        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        rows.forEach(row -> { labels.add(label.apply(row)); values.add(((Number) row[1]).longValue()); });
        return Map.of("labels", labels, "values", values);
    }

    private Map<String, Object> monthlyComplaints() {
        LocalDateTime since = YearMonth.now().minusMonths(11).atDay(1).atStartOfDay();
        Map<String, Long> values = new LinkedHashMap<>();
        for (int i = 11; i >= 0; i--) {
            YearMonth month = YearMonth.now().minusMonths(i);
            values.put(month.toString(), 0L);
        }
        complaints.monthly(since).forEach(row -> values.put(String.valueOf(row[0]), ((Number) row[1]).longValue()));
        return Map.of("labels", values.keySet().stream().map(this::monthLabel).toList(), "values", values.values());
    }

    private String monthLabel(String value) {
        try { return YearMonth.parse(value).getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + value.substring(2, 4); }
        catch (RuntimeException exception) { return value; }
    }

    private String title(String value) {
        String[] words = value.toLowerCase(Locale.ROOT).split("_");
        return java.util.Arrays.stream(words).map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(java.util.stream.Collectors.joining(" "));
    }
}
