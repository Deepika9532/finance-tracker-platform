// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/CategoryBreakdownResponse.kt
package com.finance.tracker.api.dto.response.transaction

import java.math.BigDecimal
import java.time.LocalDate

data class CategoryBreakdownResponse(
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val categories: List<CategoryBreakdown>,
    val totalAmount: BigDecimal,
    val averagePerCategory: BigDecimal,
    val categoryCount: Int
)

data class CategoryBreakdown(
    val categoryId: String,
    val categoryName: String,
    val type: String,
    val amount: BigDecimal,
    val percentage: Double,
    val transactionCount: Int,
    val averageTransaction: BigDecimal,
    val trend: Double? = null,
    val icon: String? = null,
    val color: String? = null
)