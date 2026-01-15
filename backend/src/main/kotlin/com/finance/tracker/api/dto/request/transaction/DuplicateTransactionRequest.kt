// src/main/kotlin/com/finance/tracker/api/dto/request/transaction/DuplicateTransactionRequest.kt
package com.finance.tracker.api.dto.request.transaction

import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.util.UUID

data class DuplicateTransactionRequest(
    @field:NotNull(message = "Transaction ID is required")
    val transactionId: UUID,
    
    val newDate: LocalDate? = null,
    val adjustAmount: Boolean = false,
    val amountMultiplier: Double = 1.0
)