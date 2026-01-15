// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/RecurringTransactionSuggestion.kt
package com.finance.tracker.api.dto.response.transaction

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class RecurringTransactionSuggestion(
    val suggestionId: UUID,
    val pattern: TransactionPattern,
    val confidence: Double,
    val frequency: String,
    val suggestedAmount: BigDecimal,
    val startDate: LocalDate,
    val nextOccurrence: LocalDate,
    val matchedTransactions: List<UUID>,
    val categoryId: UUID,
    val categoryName: String,
    val descriptionPattern: String
)

data class TransactionPattern(
    val patternType: String, // MONTHLY, WEEKLY, BI_WEEKLY, QUARTERLY, YEARLY
    val dayOfMonth: Int? = null,
    val dayOfWeek: String? = null,
    val weekOfMonth: Int? = null,
    val month: Int? = null
)