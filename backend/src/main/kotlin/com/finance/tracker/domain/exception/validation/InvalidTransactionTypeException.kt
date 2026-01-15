package com.financetracker.exception.validation

import com.financetracker.exception.DomainException

/**
 * Thrown when transaction type validation fails
 */
class InvalidTransactionTypeException(
    transactionType: String,
    reason: String
) : ValidationException(
    message = "Invalid transaction type: $transactionType. Reason: $reason",
    code = "INVALID_TRANSACTION_TYPE",
    details = buildDetails(transactionType, reason)
) {
    companion object {
        private fun buildDetails(transactionType: String, reason: String): Map<String, Any> {
            return mapOf(
                "transactionType" to transactionType,
                "reason" to reason,
                "suggestion" to "Use valid transaction types: INCOME, EXPENSE, TRANSFER"
            )
        }
        
        fun invalidType(transactionType: String, allowedTypes: List<String>): InvalidTransactionTypeException {
            return InvalidTransactionTypeException(
                transactionType = transactionType,
                reason = "Invalid type. Allowed types: ${allowedTypes.joinToString(", ")}"
            ).apply {
                this.details?.plus("allowedTypes" to allowedTypes)
            }
        }
        
        fun notAllowedForAccount(transactionType: String, accountType: String): InvalidTransactionTypeException {
            return InvalidTransactionTypeException(
                transactionType = transactionType,
                reason = "Transaction type not allowed for $accountType accounts"
            )
        }
        
        fun categoryMismatch(transactionType: String, categoryType: String): InvalidTransactionTypeException {
            return InvalidTransactionTypeException(
                transactionType = transactionType,
                reason = "Transaction type '$transactionType' cannot use category of type '$categoryType'"
            )
        }
        
        fun amountSignMismatch(transactionType: String, amountSign: String): InvalidTransactionTypeException {
            return InvalidTransactionTypeException(
                transactionType = transactionType,
                reason = "Transaction type '$transactionType' requires $amountSign amount"
            )
        }
        
        fun requiresCounterparty(transactionType: String): InvalidTransactionTypeException {
            return InvalidTransactionTypeException(
                transactionType = transactionType,
                reason = "Transaction type requires counterparty account"
            )
        }
        
        fun systemTransactionModification(): InvalidTransactionTypeException {
            return InvalidTransactionTypeException(
                transactionType = "SYSTEM",
                reason = "System transactions cannot be modified"
            )
        }
    }
}