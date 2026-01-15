// src/main/kotlin/com/finance/tracker/api/dto/request/transaction/AddTransactionRequest.kt
package com.finance.tracker.api.dto.request.transaction

import jakarta.validation.constraints.*
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class AddTransactionRequest(
    @field:NotNull(message = "Amount is required")
    @field:DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @field:DecimalMax(value = "999999999.99", message = "Amount must be less than 1,000,000,000")
    val amount: BigDecimal,
    
    @field:NotBlank(message = "Description is required")
    @field:Size(max = 255, message = "Description must be less than 255 characters")
    val description: String,
    
    @field:NotNull(message = "Transaction date is required")
    val transactionDate: LocalDate,
    
    @field:NotNull(message = "Type is required")
    @field:Pattern(regexp = "INCOME|EXPENSE", message = "Type must be either INCOME or EXPENSE")
    val type: String,
    
    @field:NotNull(message = "Category is required")
    val categoryId: UUID,
    
    @field:Size(max = 50, message = "Payment method must be less than 50 characters")
    val paymentMethod: String? = null,
    
    @field:Size(max = 100, message = "Location must be less than 100 characters")
    val location: String? = null,
    
    val isRecurring: Boolean = false,
    
    val recurringFrequency: String? = null,
    
    val tags: List<String> = emptyList(),
    
    @field:Pattern(
        regexp = "PENDING|COMPLETED|FAILED|CANCELLED",
        message = "Status must be PENDING, COMPLETED, FAILED, or CANCELLED"
    )
    val status: String = "COMPLETED",
    
    val notes: String? = null,
    
    val attachments: List<String> = emptyList(),
    
    @field:NotNull(message = "Currency is required")
    @field:Size(min = 3, max = 3, message = "Currency must be 3 characters")
    val currency: String = "USD"
)