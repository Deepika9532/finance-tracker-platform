// src/main/kotlin/com/finance/tracker/api/dto/response/analytics/ExpenseForecastResponse.kt
package com.finance.tracker.api.dto.response.analytics

import java.math.BigDecimal

data class ExpenseForecastResponse(
    val forecastedExpenses: List<ForecastedExpense>,
    val totalForecastedAmount: BigDecimal,
    val confidenceLevel: Double,
    val periodStart: String,
    val periodEnd: String
)

data class ForecastedExpense(
    val categoryId: String,
    val categoryName: String,
    val forecastedAmount: BigDecimal,
    val percentageOfTotal: Double
)