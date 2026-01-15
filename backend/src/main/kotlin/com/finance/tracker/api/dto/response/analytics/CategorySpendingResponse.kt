package com.finance.tracker.api.dto.response.analytics

import java.math.BigDecimal

data class CategorySpendingResponse(
    val categoryId: String,
    val categoryName: String,
    val amount: BigDecimal,
    val percentage: Double,
    val transactionCount: Int
)