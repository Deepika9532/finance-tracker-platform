package com.finance.tracker.api.dto.request.transaction

import com.finance.tracker.domain.valueobjects.TransactionType
import java.time.LocalDate
import java.util.*

data class AddTransactionRequest(
    val amount: Double,
    val description: String,
    val date: LocalDate,
    val type: TransactionType,
    val categoryId: UUID? = null,
    val paymentMethod: String? = null,
    val notes: String? = null,
    val location: String? = null,
    val tags: List<String>? = null,
    val isRecurring: Boolean? = false,
    val isPending: Boolean? = false,
    val isVerified: Boolean? = true,
    val isFlagged: Boolean? = false
)