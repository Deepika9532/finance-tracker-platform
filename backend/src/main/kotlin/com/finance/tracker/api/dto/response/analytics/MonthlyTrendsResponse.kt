// src/main/kotlin/com/finance/tracker/api/dto/response/analytics/MonthlyTrendsResponse.kt
package com.finance.tracker.api.dto.response.analytics

import java.math.BigDecimal

data class MonthlyTrendsResponse(
    val monthlyData: List<MonthlyData>,
    val overallTrend: String, // UP, DOWN, STABLE
    val incomeTrend: Double,
    val expenseTrend: Double,
    val savingsTrend: Double
)

data class MonthlyData(
    val month: String, // YYYY-MM
    val income: BigDecimal,
    val expenses: BigDecimal,
    val savings: BigDecimal,
    val savingsRate: Double
)