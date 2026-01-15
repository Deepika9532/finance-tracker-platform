package com.financetracker.exception.validation

import com.financetracker.exception.DomainException

/**
 * Thrown when currency validation fails
 */
class InvalidCurrencyException(
    currencyCode: String,
    reason: String
) : ValidationException(
    message = "Invalid currency: $currencyCode. Reason: $reason",
    code = "INVALID_CURRENCY",
    details = buildDetails(currencyCode, reason)
) {
    companion object {
        private fun buildDetails(currencyCode: String, reason: String): Map<String, Any> {
            return mapOf(
                "currencyCode" to currencyCode,
                "reason" to reason,
                "suggestion" to "Use ISO 4217 currency codes (e.g., USD, EUR, GBP)"
            )
        }
        
        fun invalidCode(currencyCode: String): InvalidCurrencyException {
            return InvalidCurrencyException(
                currencyCode = currencyCode,
                reason = "Invalid ISO 4217 currency code"
            )
        }
        
        fun notSupported(currencyCode: String, supportedCurrencies: List<String>): InvalidCurrencyException {
            return InvalidCurrencyException(
                currencyCode = currencyCode,
                reason = "Currency not supported. Supported currencies: ${supportedCurrencies.joinToString(", ")}"
            ).apply {
                this.details?.plus("supportedCurrencies" to supportedCurrencies)
            }
        }
        
        fun inactive(currencyCode: String): InvalidCurrencyException {
            return InvalidCurrencyException(
                currencyCode = currencyCode,
                reason = "Currency is inactive or obsolete"
            )
        }
        
        fun format(currencyCode: String): InvalidCurrencyException {
            return InvalidCurrencyException(
                currencyCode = currencyCode,
                reason = "Currency code must be 3 uppercase letters"
            )
        }
        
        fun sameCurrency(source: String, target: String): InvalidCurrencyException {
            return InvalidCurrencyException(
                currencyCode = "$source/$target",
                reason = "Source and target currencies cannot be the same"
            )
        }
        
        fun conversionNotSupported(source: String, target: String): InvalidCurrencyException {
            return InvalidCurrencyException(
                currencyCode = "$source/$target",
                reason = "Currency conversion not supported"
            )
        }
    }
}