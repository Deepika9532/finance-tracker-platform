// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/SplitTransactionResponse.kt
package com.finance.tracker.api.dto.response.transaction

import java.math.BigDecimal
import java.util.UUID

data class SplitTransactionResponse(
    val originalTransaction: TransactionResponse? = null,
    val splitTransactions: List<TransactionResponse>,
    val totalSplitAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val splitId: UUID,
    val message: String
)