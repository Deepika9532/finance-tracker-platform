// src/main/kotlin/com/finance/tracker/api/dto/request/savings/SavingsGoalRequest.kt
package com.finance.tracker.api.dto.request.savings

import jakarta.validation.constraints.*
import java.math.BigDecimal
import java.time.LocalDate

data class SavingsGoalRequest(
    @field:NotBlank(message = "Name is required")
    @field:Size(max = 100, message = "Name must be less than 100 characters")
    val name: String,
    
    @field:NotNull(message = "Target amount is required")
    @field:DecimalMin(value = "0.01", message = "Target amount must be greater than 0")
    val targetAmount: BigDecimal,
    
    val currentAmount: BigDecimal = BigDecimal.ZERO,
    
    val targetDate: LocalDate? = null,
    
    @field:Size(max = 50, message = "Category must be less than 50 characters")
    val category: String? = null,
    
    @field:Min(value = 1, message = "Priority must be between 1 and 5")
    @field:Max(value = 5, message = "Priority must be between 1 and 5")
    val priority: Int = 3,
    
    @field:Size(max = 500, message = "Description must be less than 500 characters")
    val description: String? = null,
    
    val icon: String? = null,
    val color: String? = null,
    
    val isCompleted: Boolean = false,
    
    @field:Pattern(
        regexp = "FIXED|PERCENTAGE|MANUAL",
        message = "Contribution type must be FIXED, PERCENTAGE, or MANUAL"
    )
    val contributionType: String = "MANUAL",
    
    val contributionAmount: BigDecimal? = null,
    val contributionPercentage: Double? = null,
    
    @field:Pattern(
        regexp = "WEEKLY|BI_WEEKLY|MONTHLY|QUARTERLY|YEARLY|ONE_TIME",
        message = "Frequency must be WEEKLY, BI_WEEKLY, MONTHLY, QUARTERLY, YEARLY, or ONE_TIME"
    )
    val contributionFrequency: String = "MONTHLY"
)