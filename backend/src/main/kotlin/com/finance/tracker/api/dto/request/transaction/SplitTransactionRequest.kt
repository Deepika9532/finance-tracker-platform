// src/main/kotlin/com/finance/tracker/api/dto/request/transaction/SplitTransactionRequest.kt
package com.finance.tracker.api.dto.request.transaction

import jakarta.validation.constraints.*
import java.math.BigDecimal
import java.util.UUID

data class SplitTransactionRequest(
    @field:NotNull(message = "Original transaction ID is required")
    val originalTransactionId: UUID,
    
    @field:NotEmpty(message = "At least one split is required")
    val splits: List<TransactionSplit>
)

data class TransactionSplit(
    @field:NotNull(message = "Amount is required")
    @field:DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    val amount: BigDecimal,
    
    @field:NotNull(message = "Category is required")
    val categoryId: UUID,
    
    @field:NotBlank(message = "Description is required")
    val description: String,
    
    val tags: List<String> = emptyList()
)