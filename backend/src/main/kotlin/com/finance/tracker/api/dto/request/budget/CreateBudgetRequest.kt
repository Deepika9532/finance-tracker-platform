// src/main/kotlin/com/finance/tracker/api/dto/request/budget/CreateBudgetRequest.kt
package com.finance.tracker.api.dto.request.budget

import jakarta.validation.constraints.NotEmpty

data class CreateBudgetRequest(
    @field:NotEmpty(message = "At least one budget is required")
    val budgets: List<AddBudgetRequest>
)