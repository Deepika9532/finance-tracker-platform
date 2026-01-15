// src/main/kotlin/com/finance/tracker/api/dto/response/analytics/FinancialHealthResponse.kt
package com.finance.tracker.api.dto.response.analytics

import java.math.BigDecimal

data class FinancialHealthResponse(
    val healthScore: Int, // 0-100
    val healthGrade: String, // A+, A, B, C, D, F
    val financialRatios: FinancialRatios,
    val recommendations: List<String>,
    val insights: List<String>,
    val periodStart: String,
    val periodEnd: String
)

data class FinancialRatios(
    val savingsRate: Double,
    val debtToIncomeRatio: Double,
    val expenseToIncomeRatio: Double,
    val emergencyFundMonths: Double
)