// src/main/kotlin/com/finance/tracker/api/dto/request/budget/UpdateBudgetRequest.kt
package com.finance.tracker.api.dto.request.budget

import jakarta.validation.constraints.*
import java.math.BigDecimal

data class UpdateBudgetRequest(
    @field:DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @field:DecimalMax(value = "999999999.99", message = "Amount must be less than 1,000,000,000")
    val amount: BigDecimal? = null,
    
    @field:Min(value = 0, message = "Notification threshold must be between 0 and 100")
    @field:Max(value = 100, message = "Notification threshold must be between 0 and 100")
    val notificationThreshold: Int? = null,
    
    @field:Size(max = 500, message = "Notes must be less than 500 characters")
    val notes: String? = null
)