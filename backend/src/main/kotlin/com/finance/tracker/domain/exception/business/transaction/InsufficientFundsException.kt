package com.financetracker.exception.transaction

import com.financetracker.exception.DomainException
import java.math.BigDecimal

/**
 * Thrown when there are insufficient funds to complete a transaction
 */
class InsufficientFundsException(
    accountId: String,
    currentBalance: BigDecimal,
    requiredAmount: BigDecimal
) : DomainException(
    message = "Insufficient funds in account $accountId. " +
              "Current balance: $currentBalance, Required: $requiredAmount",
    code = "INSUFFICIENT_FUNDS",
    details = mapOf(
        "accountId" to accountId,
        "currentBalance" to currentBalance,
        "requiredAmount" to requiredAmount,
        "deficit" to requiredAmount.subtract(currentBalance)
    )
) {
    constructor(
        accountId: String,
        accountName: String,
        currentBalance: BigDecimal,
        requiredAmount: BigDecimal
    ) : this(accountId, currentBalance, requiredAmount) {
        // Additional constructor with account name
    }
}