// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/TransactionListResponse.kt
package com.finance.tracker.api.dto.response.transaction

import org.springframework.data.domain.Page

data class TransactionListResponse(
    val transactions: List<TransactionResponse>,
    val totalItems: Long,
    val totalPages: Int,
    val currentPage: Int,
    val pageSize: Int,
    val hasNext: Boolean,
    val hasPrevious: Boolean,
    val summary: TransactionSummary? = null
) {
    companion object {
        fun fromPage(page: Page<TransactionResponse>): TransactionListResponse {
            return TransactionListResponse(
                transactions = page.content,
                totalItems = page.totalElements,
                totalPages = page.totalPages,
                currentPage = page.number,
                pageSize = page.size,
                hasNext = page.hasNext(),
                hasPrevious = page.hasPrevious()
            )
        }
    }
}

data class TransactionSummary(
    val totalIncome: Double,
    val totalExpense: Double,
    val netAmount: Double,
    val averageTransaction: Double
)