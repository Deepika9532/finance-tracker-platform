// src/main/kotlin/com/finance/tracker/api/dto/response/analytics/CategorySummaryResponse.kt
package com.finance.tracker.api.dto.response.analytics

import java.math.BigDecimal
import java.time.LocalDate

data class CategorySummaryResponse(
    val categoryId: String,
    val categoryName: String,
    val type: String,
    val period: Period,
    val summary: CategorySummary,
    val trends: CategoryTrends,
    val transactions: CategoryTransactions,
    val benchmarks: CategoryBenchmarks? = null,
    val recommendations: List<CategoryRecommendation>
)

data class Period(
    val startDate: LocalDate,
    val endDate: LocalDate
)

data class CategorySummary(
    val totalAmount: BigDecimal,
    val transactionCount: Int,
    val averageTransaction: BigDecimal,
    val medianTransaction: BigDecimal,
    largestTransaction: TransactionDetail?,
    smallestTransaction: TransactionDetail?,
    frequency: String,
    dailyAverage: BigDecimal,
    percentageOfTotal: Double
)

data class TransactionDetail(
    val date: LocalDate,
    val amount: BigDecimal,
    val description: String
)

data class CategoryTrends(
    val amountTrend: Trend,
    val frequencyTrend: Trend,
    val averageTransactionTrend: Trend,
    val seasonalPatterns: List<SeasonalPattern>,
    val forecast: Forecast
)

data class Trend(
    val direction: String, // UP, DOWN, STABLE
    val percentageChange: Double,
    val strength: Double,
    val isSignificant: Boolean
)

data class SeasonalPattern(
    val pattern: String,
    val strength: Double,
    val months: List<String>
)

data class Forecast(
    val nextMonth: BigDecimal,
    val confidenceInterval: ConfidenceInterval,
    val accuracyScore: Double
)

data class CategoryTransactions(
    val recentTransactions: List<CategoryTransaction>,
    val recurringTransactions: List<RecurringTransaction>,
    val typicalAmounts: List<TypicalAmount>
)

data class CategoryTransaction(
    val date: LocalDate,
    val amount: BigDecimal,
    val description: String,
    val paymentMethod: String?,
    val location: String?
)

data class RecurringTransaction(
    val pattern: String,
    val averageAmount: BigDecimal,
    val lastDate: LocalDate,
    val nextExpectedDate: LocalDate?,
    val confidence: Double
)

data class TypicalAmount(
    val amountRange: String,
    val frequency: Int,
    val percentage: Double
)

data class CategoryBenchmarks(
    val personalAverage: BigDecimal,
    val peerAverage: BigDecimal,
    val percentageDifference: Double,
    val percentile: Double,
    val recommendation: String? = null
)

data class CategoryRecommendation(
    val type: String, // BUDGET_ADJUSTMENT, SPENDING_REDUCTION, CATEGORY_REVIEW
    val message: String,
    val action: String,
    val priority: String,
    val estimatedImpact: BigDecimal? = null
)