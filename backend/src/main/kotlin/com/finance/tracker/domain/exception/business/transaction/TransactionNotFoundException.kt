package com.financetracker.exception.transaction

import com.financetracker.exception.DomainException

/**
 * Thrown when a transaction cannot be found by the provided identifier
 */
class TransactionNotFoundException(
    transactionId: String
) : DomainException(
    message = "Transaction with ID '$transactionId' not found",
    code = "TRANSACTION_NOT_FOUND",
    details = mapOf(
        "transactionId" to transactionId,
        "entityType" to "TRANSACTION"
    )
) {
    constructor(transactionId: Long) : this(transactionId.toString())
}