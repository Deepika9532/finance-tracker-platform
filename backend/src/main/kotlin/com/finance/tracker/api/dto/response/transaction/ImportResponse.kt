// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/ImportResponse.kt
package com.finance.tracker.api.dto.response.transaction

data class ImportResponse(
    val success: Boolean,
    val importedCount: Int,
    val failedCount: Int,
    val duplicateCount: Int = 0,
    val skippedCount: Int = 0,
    val totalProcessed: Int,
    val errors: List<ImportError> = emptyList(),
    val duplicates: List<ImportDuplicate> = emptyList(),
    val importId: String? = null,
    val importTimestamp: String
)

data class ImportError(
    val row: Int,
    val column: String,
    val value: String?,
    val error: String
)

data class ImportDuplicate(
    val row: Int,
    val transactionDate: String,
    val amount: String,
    val description: String,
    val existingTransactionId: String
)