// src/main/kotlin/com/finance/tracker/api/dto/request/transaction/BulkTransactionRequest.kt
package com.finance.tracker.api.dto.request.transaction

import jakarta.validation.constraints.NotEmpty

data class BulkTransactionRequest(
    @field:NotEmpty(message = "At least one transaction is required")
    val transactions: List<AddTransactionRequest>,
    
    val importSource: String? = null,
    val overrideDuplicates: Boolean = false
)