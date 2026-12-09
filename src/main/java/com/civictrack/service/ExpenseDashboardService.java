package com.civictrack.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Central source for the fictional corporate expense plan shown in the admin
 * dashboard. Values are examples for demonstration and are not audited data.
 */
@Service
public class ExpenseDashboardService {
    private static final BigDecimal ANNUAL_BUDGET_CR = new BigDecimal("30.00");
    private static final List<ExpenseAllocation> ANNUAL_ALLOCATIONS = List.of(
            new ExpenseAllocation("Employee Salaries & Benefits", new BigDecimal("12.50")),
            new ExpenseAllocation("Infrastructure & Facilities", new BigDecimal("4.80")),
            new ExpenseAllocation("Operations & Logistics", new BigDecimal("3.20")),
            new ExpenseAllocation("Marketing & Advertising", new BigDecimal("2.35")),
            new ExpenseAllocation("Technology & Software", new BigDecimal("1.75")),
            new ExpenseAllocation("Administration", new BigDecimal("0.90")),
            new ExpenseAllocation("Travel & Accommodation", new BigDecimal("0.65")),
            new ExpenseAllocation("Contingency & Miscellaneous", new BigDecimal("0.85"))
    );
    private static final List<String> FINANCIAL_YEAR_MONTHS = List.of(
            "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec", "Jan", "Feb", "Mar"
    );
    // A light seasonal spread. The monthly weights are a distribution of the
    // annual total, not separately-entered expense amounts.
    private static final List<Integer> MONTHLY_WEIGHTS = List.of(7, 7, 8, 8, 8, 8, 8, 8, 9, 9, 10, 10);

    public ExpenseDashboardSummary summary() {
        BigDecimal annualExpenses = annualTotal();
        List<CategorySummary> categories = ANNUAL_ALLOCATIONS.stream()
                .map(allocation -> new CategorySummary(
                        allocation.name(),
                        allocation.amountCr(),
                        percentage(allocation.amountCr(), annualExpenses),
                        formatCrores(allocation.amountCr())))
                .toList();
        CategorySummary largestCategory = categories.stream()
                .max((left, right) -> left.amountCr().compareTo(right.amountCr()))
                .orElseThrow();

        return new ExpenseDashboardSummary(
                ANNUAL_BUDGET_CR,
                annualExpenses,
                ANNUAL_BUDGET_CR.subtract(annualExpenses).setScale(2, RoundingMode.HALF_UP),
                ANNUAL_BUDGET_CR.signum() == 0
                        ? BigDecimal.ZERO.setScale(2)
                        : annualExpenses.multiply(BigDecimal.valueOf(100))
                                .divide(ANNUAL_BUDGET_CR, 2, RoundingMode.HALF_UP),
                annualExpenses.divide(BigDecimal.valueOf(FINANCIAL_YEAR_MONTHS.size()), 2, RoundingMode.HALF_UP),
                largestCategory.name(),
                categories,
                monthlyExpenses(annualExpenses));
    }

    public Map<String, Object> chartData() {
        ExpenseDashboardSummary summary = summary();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("expenseCategories", Map.of(
                "labels", summary.categories().stream().map(CategorySummary::name).toList(),
                "values", summary.categories().stream().map(CategorySummary::amountCr).toList(),
                "percentages", summary.categories().stream().map(CategorySummary::percentage).toList()));
        result.put("monthlyExpenses", Map.of(
                "labels", summary.monthlyExpenses().stream().map(MonthlyExpense::month).toList(),
                "values", summary.monthlyExpenses().stream().map(MonthlyExpense::amountCr).toList()));
        return result;
    }

    private BigDecimal annualTotal() {
        return ANNUAL_ALLOCATIONS.stream()
                .map(ExpenseAllocation::amountCr)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private List<MonthlyExpense> monthlyExpenses(BigDecimal annualTotal) {
        if (MONTHLY_WEIGHTS.size() != FINANCIAL_YEAR_MONTHS.size()
                || MONTHLY_WEIGHTS.stream().mapToInt(Integer::intValue).sum() != 100) {
            throw new IllegalStateException("Monthly expense weights must cover the financial year and total 100%.");
        }

        List<MonthlyExpense> months = new ArrayList<>(FINANCIAL_YEAR_MONTHS.size());
        BigDecimal allocated = BigDecimal.ZERO;
        for (int i = 0; i < FINANCIAL_YEAR_MONTHS.size(); i++) {
            BigDecimal amount = i == FINANCIAL_YEAR_MONTHS.size() - 1
                    ? annualTotal.subtract(allocated)
                    : annualTotal.multiply(BigDecimal.valueOf(MONTHLY_WEIGHTS.get(i)))
                            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            amount = amount.setScale(2, RoundingMode.HALF_UP);
            months.add(new MonthlyExpense(FINANCIAL_YEAR_MONTHS.get(i), amount));
            allocated = allocated.add(amount);
        }
        return List.copyOf(months);
    }

    private BigDecimal percentage(BigDecimal amount, BigDecimal total) {
        if (total.signum() == 0) return BigDecimal.ZERO.setScale(2);
        return amount.multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP);
    }

    private String formatCrores(BigDecimal amountCr) {
        if (amountCr.compareTo(BigDecimal.ONE) >= 0) {
            return "₹" + amountCr.setScale(2, RoundingMode.HALF_UP).toPlainString() + " Cr";
        }
        return "₹" + amountCr.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP).toPlainString() + " L";
    }

    private record ExpenseAllocation(String name, BigDecimal amountCr) { }

    public record CategorySummary(String name, BigDecimal amountCr, BigDecimal percentage, String formattedAmount) { }

    public record MonthlyExpense(String month, BigDecimal amountCr) { }

    public record ExpenseDashboardSummary(
            BigDecimal annualBudgetCr,
            BigDecimal annualExpensesCr,
            BigDecimal remainingBudgetCr,
            BigDecimal budgetUtilisationPercent,
            BigDecimal averageMonthlyExpensesCr,
            String largestCategory,
            List<CategorySummary> categories,
            List<MonthlyExpense> monthlyExpenses) { }
}
