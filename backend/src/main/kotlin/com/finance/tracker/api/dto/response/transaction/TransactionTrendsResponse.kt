// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/TransactionTrendsResponse.kt
package com.finance.tracker.api.dto.response.transaction

import java.math.BigDecimal
import java.time.LocalDate

data class TransactionTrendsResponse(
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val trends: List<MonthlyTrend>,
    val overallTrend: String,
    val trendStrength: Double,
    val forecast: List<ForecastData>,
    val seasonalPatterns: List<SeasonalPattern>,
    val anomalies: List<Anomaly>
)

data class MonthlyTrend(
    val month: String,
    val year: Int,
    val income: BigDecimal,
    val expense: BigDecimal,
    val savings: BigDecimal,
    val transactionCount: Int,
    val averageTransaction: BigDecimal,
    val trend: Double
)

data class ForecastData(
    val month: String,
    val year: Int,
    val predictedIncome: BigDecimal,
    val predictedExpense: BigDecimal,
    val predictedSavings: BigDecimal,
    val confidenceInterval: ConfidenceInterval
)

data class ConfidenceInterval(
    val lowerBound: BigDecimal,
    val upperBound: BigDecimal
)

data class SeasonalPattern(
    val patternType: String,
    val strength: Double,
    val period: String,
    val description: String
)

data class Anomaly(
    val date: LocalDate,
    val amount: BigDecimal,
    val expectedAmount: BigDecimal,
    val deviation: Double,
    val categoryId: String,
    val categoryName: String
)