// src/main/kotlin/com/finance/tracker/api/dto/response/analytics/SavingsRateResponse.kt
package com.finance.tracker.api.dto.response.analytics

import java.math.BigDecimal

data class SavingsRateResponse(
    val savingsRate: Double,
    val totalIncome: BigDecimal,
    val totalSavings: BigDecimal,
    val periodStart: String,
    val periodEnd: String
)