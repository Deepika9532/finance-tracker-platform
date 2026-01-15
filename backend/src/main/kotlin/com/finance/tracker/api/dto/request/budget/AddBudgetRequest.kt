// src/main/kotlin/com/finance/tracker/api/dto/request/budget/AddBudgetRequest.kt
package com.finance.tracker.api.dto.request.budget

import jakarta.validation.constraints.*
import java.math.BigDecimal
import java.util.UUID

data class AddBudgetRequest(
    @field:NotNull(message = "Category ID is required")
    val categoryId: UUID,
    
    @field:NotNull(message = "Amount is required")
    @field:DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @field:DecimalMax(value = "999999999.99", message = "Amount must be less than 1,000,000,000")
    val amount: BigDecimal,
    
    @field:NotNull(message = "Month is required")
    @field:Min(value = 1, message = "Month must be between 1 and 12")
    @field:Max(value = 12, message = "Month must be between 1 and 12")
    val month: Int,
    
    @field:NotNull(message = "Year is required")
    @field:Min(value = 2020, message = "Year must be 2020 or later")
    @field:Max(value = 2100, message = "Year must be 2100 or earlier")
    val year: Int,
    
    @field:Min(value = 0, message = "Notification threshold must be between 0 and 100")
    @field:Max(value = 100, message = "Notification threshold must be between 0 and 100")
    val notificationThreshold: Int = 80,
    
    @field:Size(max = 500, message = "Notes must be less than 500 characters")
    val notes: String? = null
)