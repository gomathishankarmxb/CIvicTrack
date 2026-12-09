package com.civictrack.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpenseDashboardServiceTest {
    private final ExpenseDashboardService expenses = new ExpenseDashboardService();

    @Test
    void derivesAnnualBudgetMetricsFromCategoryAmounts() {
        var summary = expenses.summary();

        assertEquals(new BigDecimal("30.00"), summary.annualBudgetCr());
        assertEquals(new BigDecimal("27.00"), summary.annualExpensesCr());
        assertEquals(new BigDecimal("3.00"), summary.remainingBudgetCr());
        assertEquals(new BigDecimal("90.00"), summary.budgetUtilisationPercent());
        assertEquals(new BigDecimal("2.25"), summary.averageMonthlyExpensesCr());
        assertEquals("Employee Salaries & Benefits", summary.largestCategory());
        assertEquals(new BigDecimal("27.00"), summary.categories().stream()
                .map(ExpenseDashboardService.CategorySummary::amountCr)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Test
    void monthlyAllocationsSumToTheAnnualExpenseTotal() {
        var summary = expenses.summary();

        assertEquals(12, summary.monthlyExpenses().size());
        assertEquals(new BigDecimal("27.00"), summary.monthlyExpenses().stream()
                .map(ExpenseDashboardService.MonthlyExpense::amountCr)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Test
    void categoryLabelsAmountsAndSharesAreDerivedFromOneAllocationList() {
        Map<String, Object> chart = expenses.chartData();
        Map<?, ?> categories = (Map<?, ?>) chart.get("expenseCategories");
        List<?> labels = (List<?>) categories.get("labels");
        List<?> values = (List<?>) categories.get("values");
        List<?> percentages = (List<?>) categories.get("percentages");

        assertEquals(8, labels.size());
        assertEquals("Employee Salaries & Benefits", labels.getFirst());
        assertEquals(new BigDecimal("12.50"), values.getFirst());
        assertEquals(new BigDecimal("46.30"), percentages.getFirst());
        assertEquals(new BigDecimal("100.00"), percentages.stream()
                .map(value -> new BigDecimal(value.toString()))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        assertTrue(expenses.summary().categories().stream()
                .anyMatch(category -> category.name().equals("Administration")
                        && category.formattedAmount().equals("₹90.00 L")));
    }
}
