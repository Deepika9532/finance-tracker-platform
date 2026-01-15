package com.financetracker.exception.transaction

import com.financetracker.exception.DomainException
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Thrown when a transaction is invalid (e.g., zero amount, invalid dates)
 */
class InvalidTransactionException(
    message: String,
    code: String = "INVALID_TRANSACTION",
    details: Map<String, Any>? = null
) : DomainException(message, code, details) {
    
    companion object {
        fun invalidAmount(amount: BigDecimal): InvalidTransactionException {
            return InvalidTransactionException(
                message = "Transaction amount must be non-zero. Amount: $amount",
                code = "INVALID_TRANSACTION_AMOUNT",
                details = mapOf("amount" to amount)
            )
        }
        
        fun invalidDate(date: LocalDateTime, reason: String): InvalidTransactionException {
            return InvalidTransactionException(
                message = "Invalid transaction date: $date. Reason: $reason",
                code = "INVALID_TRANSACTION_DATE",
                details = mapOf(
                    "date" to date.toString(),
                    "reason" to reason
                )
            )
        }
        
        fun sameAccountTransfer(): InvalidTransactionException {
            return InvalidTransactionException(
                message = "Cannot transfer funds between the same account",
                code = "SAME_ACCOUNT_TRANSFER"
            )
        }
    }
}