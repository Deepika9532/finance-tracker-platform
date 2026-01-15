// src/main/kotlin/com/finance/tracker/api/dto/request/transaction/TransactionFilterRequest.kt
package com.finance.tracker.api.dto.request.transaction

import jakarta.validation.constraints.*
import java.time.LocalDate
import java.util.UUID

data class TransactionFilterRequest(
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val categoryId: UUID? = null,
    
    @field:Pattern(regexp = "INCOME|EXPENSE|ALL", message = "Type must be INCOME, EXPENSE, or ALL")
    val type: String = "ALL",
    
    val paymentMethod: String? = null,
    val minAmount: Double? = null,
    val maxAmount: Double? = null,
    val tags: List<String>? = null,
    val description: String? = null,
    val isRecurring: Boolean? = null,
    
    @field:Pattern(
        regexp = "PENDING|COMPLETED|FAILED|CANCELLED|ALL",
        message = "Status must be PENDING, COMPLETED, FAILED, CANCELLED, or ALL"
    )
    val status: String = "ALL",
    
    @field:Min(value = 0, message = "Page must be greater than or equal to 0")
    val page: Int = 0,
    
    @field:Min(value = 1, message = "Size must be greater than or equal to 1")
    @field:Max(value = 100, message = "Size must be less than or equal to 100")
    val size: Int = 20,
    
    val sortBy: String = "transactionDate",
    
    @field:Pattern(regexp = "ASC|DESC", message = "Sort direction must be ASC or DESC")
    val sortDirection: String = "DESC"
)