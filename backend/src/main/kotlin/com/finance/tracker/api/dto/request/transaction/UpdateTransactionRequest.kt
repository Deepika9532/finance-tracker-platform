// src/main/kotlin/com/finance/tracker/api/dto/request/transaction/UpdateTransactionRequest.kt
package com.finance.tracker.api.dto.request.transaction

import jakarta.validation.constraints.*
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class UpdateTransactionRequest(
    @field:DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @field:DecimalMax(value = "999999999.99", message = "Amount must be less than 1,000,000,000")
    val amount: BigDecimal? = null,
    
    @field:Size(max = 255, message = "Description must be less than 255 characters")
    val description: String? = null,
    
    val transactionDate: LocalDate? = null,
    
    @field:Pattern(regexp = "INCOME|EXPENSE", message = "Type must be either INCOME or EXPENSE")
    val type: String? = null,
    
    val categoryId: UUID? = null,
    
    @field:Size(max = 50, message = "Payment method must be less than 50 characters")
    val paymentMethod: String? = null,
    
    @field:Size(max = 100, message = "Location must be less than 100 characters")
    val location: String? = null,
    
    val isRecurring: Boolean? = null,
    
    val recurringFrequency: String? = null,
    
    val tags: List<String>? = null,
    
    @field:Pattern(
        regexp = "PENDING|COMPLETED|FAILED|CANCELLED",
        message = "Status must be PENDING, COMPLETED, FAILED, or CANCELLED"
    )
    val status: String? = null,
    
    val notes: String? = null,
    
    val attachments: List<String>? = null
)