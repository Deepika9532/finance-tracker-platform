package com.financetracker.exception.validation

import com.financetracker.exception.DomainException
import java.math.BigDecimal

/**
 * Thrown when amount validation fails
 */
class InvalidAmountException(
    amount: BigDecimal,
    reason: String
) : ValidationException(
    message = "Invalid amount: $amount. Reason: $reason",
    code = "INVALID_AMOUNT",
    details = buildDetails(amount, reason)
) {
    companion object {
        private fun buildDetails(amount: BigDecimal, reason: String): Map<String, Any> {
            return mapOf(
                "amount" to amount,
                "reason" to reason,
                "validationRule" to "amount > 0 and within valid range"
            )
        }
        
        fun zeroOrNegative(): InvalidAmountException {
            return InvalidAmountException(
                amount = BigDecimal.ZERO,
                reason = "Amount must be greater than zero"
            )
        }
        
        fun tooSmall(amount: BigDecimal, minAmount: BigDecimal): InvalidAmountException {
            return InvalidAmountException(
                amount = amount,
                reason = "Amount must be at least $minAmount"
            )
        }
        
        fun tooLarge(amount: BigDecimal, maxAmount: BigDecimal): InvalidAmountException {
            return InvalidAmountException(
                amount = amount,
                reason = "Amount must not exceed $maxAmount"
            )
        }
        
        fun invalidDecimalPlaces(amount: BigDecimal, allowedPlaces: Int): InvalidAmountException {
            return InvalidAmountException(
                amount = amount,
                reason = "Amount can have at most $allowedPlaces decimal places"
            )
        }
        
        fun exceedsBalance(amount: BigDecimal, balance: BigDecimal): InvalidAmountException {
            return InvalidAmountException(
                amount = amount,
                reason = "Amount exceeds available balance: $balance"
            )
        }
        
        fun insufficientForFee(amount: BigDecimal, fee: BigDecimal): InvalidAmountException {
            val total = amount.add(fee)
            return InvalidAmountException(
                amount = amount,
                reason = "Amount plus fee ($fee) exceeds limit. Total: $total"
            )
        }
        
        fun invalidForTransactionType(amount: BigDecimal, transactionType: String): InvalidAmountException {
            return InvalidAmountException(
                amount = amount,
                reason = "Amount invalid for transaction type: $transactionType"
            )
        }
        
        fun roundingRequired(amount: BigDecimal, roundingMode: String): InvalidAmountException {
            return InvalidAmountException(
                amount = amount,
                reason = "Amount requires rounding. Use $roundingMode rounding mode"
            )
        }
    }
}