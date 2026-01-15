// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/TransactionResponse.kt
package com.finance.tracker.api.dto.response.transaction

import com.finance.tracker.domain.entities.Category
import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.entities.User
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class TransactionResponse(
    val id: UUID,
    val amount: BigDecimal,
    val description: String,
    val transactionDate: LocalDate,
    val type: String,
    val category: CategoryResponse,
    val paymentMethod: String? = null,
    val location: String? = null,
    val isRecurring: Boolean = false,
    val recurringFrequency: String? = null,
    val tags: List<String> = emptyList(),
    val status: String = "COMPLETED",
    val notes: String? = null,
    val attachments: List<String> = emptyList(),
    val currency: String = "USD",
    val createdAt: Instant,
    val updatedAt: Instant,
    val splitFrom: UUID? = null,
    val splitTransactions: List<UUID> = emptyList()
) {
    companion object {
        fun fromTransaction(transaction: Transaction): TransactionResponse {
            return TransactionResponse(
                id = transaction.id!!,
                amount = transaction.amount,
                description = transaction.description ?: "",
                transactionDate = transaction.transactionDate,
                type = transaction.type,
                category = CategoryResponse.fromCategory(transaction.category),
                paymentMethod = transaction.paymentMethod,
                location = transaction.location,
                isRecurring = transaction.isRecurring,
                recurringFrequency = transaction.recurringFrequency,
                tags = transaction.tags ?: emptyList(),
                status = transaction.status ?: "COMPLETED",
                notes = transaction.notes,
                attachments = transaction.attachments ?: emptyList(),
                currency = transaction.currency ?: "USD",
                createdAt = transaction.createdAt,
                updatedAt = transaction.updatedAt,
                splitFrom = transaction.splitFrom,
                splitTransactions = transaction.splitTransactions ?: emptyList()
            )
        }
    }
}