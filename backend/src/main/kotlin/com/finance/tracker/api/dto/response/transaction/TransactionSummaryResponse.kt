// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/TransactionSummaryResponse.kt
package com.finance.tracker.api.dto.response.transaction

import java.math.BigDecimal
import java.time.LocalDate

data class TransactionSummaryResponse(
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netAmount: BigDecimal,
    val savingsRate: Double,
    val averageDailySpending: BigDecimal,
    val largestTransaction: BigDecimal,
    val smallestTransaction: BigDecimal,
    val transactionCount: Int,
    val categoryBreakdown: List<CategorySummary>,
    val topSpendingCategories: List<CategorySpending>,
    val monthlyComparison: MonthlyComparison? = null
)

data class CategorySummary(
    val categoryId: String,
    val categoryName: String,
    val amount: BigDecimal,
    val percentage: Double,
    val type: String,
    val transactionCount: Int
)

data class CategorySpending(
    val categoryId: String,
    val categoryName: String,
    val amount: BigDecimal,
    val averageMonthly: BigDecimal,
    val trend: Double
)

data class MonthlyComparison(
    val currentMonth: MonthData,
    val previousMonth: MonthData,
    val percentageChange: Double
)

data class MonthData(
    val month: String,
    val income: BigDecimal,
    val expense: BigDecimal,
    val savings: BigDecimal
)