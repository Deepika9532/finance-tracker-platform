// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/TransactionStatsResponse.kt
package com.finance.tracker.api.dto.response.transaction

import java.math.BigDecimal
import java.time.LocalDate

data class TransactionStatsResponse(
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val totalStats: TotalStats,
    val dailyStats: DailyStats,
    val categoryStats: CategoryStats,
    val paymentMethodStats: PaymentMethodStats,
    val locationStats: LocationStats,
    val timeStats: TimeStats
)

data class TotalStats(
    val totalTransactions: Int,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netAmount: BigDecimal,
    val averageTransaction: BigDecimal,
    val medianTransaction: BigDecimal
)

data class DailyStats(
    val averageDailyTransactions: Double,
    val busiestDay: DayStats,
    val slowestDay: DayStats,
    val dailyAverageSpending: BigDecimal
)

data class DayStats(
    val day: String,
    val transactionCount: Int,
    val amount: BigDecimal
)

data class CategoryStats(
    val topSpendingCategory: CategoryStat,
    val topIncomeCategory: CategoryStat,
    val categoryCount: Int,
    val uncategorizedCount: Int
)

data class CategoryStat(
    val categoryId: String,
    val categoryName: String,
    val amount: BigDecimal,
    val percentage: Double
)

data class PaymentMethodStats(
    val methods: List<MethodStat>,
    val mostUsedMethod: String,
    val methodCount: Int
)

data class MethodStat(
    val method: String,
    val count: Int,
    val amount: BigDecimal,
    val percentage: Double
)

data class LocationStats(
    val locations: List<LocationStat>,
    val mostFrequentLocation: String,
    val locationCount: Int
)

data class LocationStat(
    val location: String,
    val count: Int,
    val amount: BigDecimal
)

data class TimeStats(
    val morningTransactions: Int,
    val afternoonTransactions: Int,
    val eveningTransactions: Int,
    val nightTransactions: Int,
    val peakHour: Int,
    val averageTransactionTime: String
)