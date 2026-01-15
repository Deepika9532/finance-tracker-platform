// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/BulkOperationResponse.kt
package com.finance.tracker.api.dto.response.transaction

import java.util.UUID

data class BulkOperationResponse(
    val operationId: UUID,
    val operationType: String,
    val totalProcessed: Int,
    val successCount: Int,
    val failedCount: Int,
    val skippedCount: Int = 0,
    val errors: List<BulkError> = emptyList(),
    val status: String,
    val completedAt: String? = null,
    val estimatedTimeRemaining: String? = null,
    val results: List<BulkResult> = emptyList()
)

data class BulkError(
    val index: Int,
    val transactionId: UUID? = null,
    val error: String,
    val details: String? = null
)

data class BulkResult(
    val index: Int,
    val transactionId: UUID,
    val status: String,
    val message: String? = null
)