// src/main/kotlin/com/finance/tracker/api/dto/response/analytics/IncomeExpenseResponse.kt
package com.finance.tracker.api.dto.response.analytics

import java.math.BigDecimal

data class IncomeExpenseResponse(
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netSavings: BigDecimal,
    val incomeExpenseRatio: Double,
    val savingsRate: Double,
    val periodStart: String,
    val periodEnd: String
)