// src/main/kotlin/com/finance/tracker/api/dto/response/analytics/MonthlySummaryResponse.kt
package com.finance.tracker.api.dto.response.analytics

import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

data class MonthlySummaryResponse(
    val summaries: List<MonthSummary>,
    val overall: OverallSummary,
    val trends: MonthlyTrends,
    val comparisons: MonthlyComparisons
)

data class MonthSummary(
    val month: YearMonth,
    val income: BigDecimal,
    val expense: BigDecimal,
    val savings: BigDecimal,
    val savingsRate: Double,
    val transactionCount: Int,
    val averageTransaction: BigDecimal,
    val largestExpense: ExpenseItem? = null,
    val largestIncome: IncomeItem? = null,
    val categoryBreakdown: Map<String, CategoryMonthly>
)

data class ExpenseItem(
    val date: LocalDate,
    val amount: BigDecimal,
    val category: String,
    val description: String
)

data class IncomeItem(
    val date: LocalDate,
    val amount: BigDecimal,
    val source: String,
    val description: String
)

data class CategoryMonthly(
    val categoryId: String,
    val categoryName: String,
    val amount: BigDecimal,
    val percentage: Double,
    val averageDaily: BigDecimal,
    val transactionCount: Int
)

data class OverallSummary(
    val totalMonths: Int,
    val averageMonthlyIncome: BigDecimal,
    val averageMonthlyExpense: BigDecimal,
    val averageMonthlySavings: BigDecimal,
    val averageSavingsRate: Double,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val totalSavings: BigDecimal,
    bestMonth: YearMonth?,
    worstMonth: YearMonth?
)

data class MonthlyTrends(
    val incomeTrend: String, // UP, DOWN, STABLE
    val expenseTrend: String,
    val savingsTrend: String,
    val incomeVolatility: Double,
    val expenseVolatility: Double
)

data class MonthlyComparisons(
    val monthOverMonth: List<MonthComparison>,
    val yearOverYear: List<YearComparison>,
    val seasonalComparisons: List<SeasonalComparison>
)

data class MonthComparison(
    val month: YearMonth,
    val previousMonth: YearMonth,
    val incomeChange: Double,
    val expenseChange: Double,
    val savingsChange: Double
)

data class YearComparison(
    val year: Int,
    val previousYear: Int,
    val incomeChange: Double,
    val expenseChange: Double,
    val savingsChange: Double
)

data class SeasonalComparison(
    val season: String,
    val year: Int,
    val averageIncome: BigDecimal,
    val averageExpense: BigDecimal,
    val averageSavings: BigDecimal
)