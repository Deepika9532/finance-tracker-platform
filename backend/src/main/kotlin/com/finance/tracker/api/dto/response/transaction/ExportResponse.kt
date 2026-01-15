// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/ExportResponse.kt
package com.finance.tracker.api.dto.response.transaction

data class ExportResponse(
    val success: Boolean,
    val exportId: String,
    val fileUrl: String? = null,
    val fileName: String,
    val fileSize: Long? = null,
    val format: String,
    val transactionCount: Int,
    val exportTimestamp: String,
    val expiresAt: String? = null,
    val downloadUrl: String? = null
)