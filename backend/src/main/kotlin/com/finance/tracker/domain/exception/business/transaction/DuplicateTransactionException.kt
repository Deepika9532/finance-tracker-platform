package com.financetracker.exception.transaction

import com.financetracker.exception.DomainException
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Thrown when a duplicate transaction is detected
 */
class DuplicateTransactionException(
    externalId: String? = null,
    amount: BigDecimal,
    date: LocalDateTime,
    description: String? = null
) : DomainException(
    message = buildDuplicateMessage(externalId, amount, date, description),
    code = "DUPLICATE_TRANSACTION",
    details = buildDuplicateDetails(externalId, amount, date, description)
) {
    companion object {
        private fun buildDuplicateMessage(
            externalId: String?,
            amount: BigDecimal,
            date: LocalDateTime,
            description: String?
        ): String {
            val base = "Duplicate transaction detected"
            val details = listOfNotNull(
                externalId?.let { "External ID: $it" },
                "Amount: $amount",
                "Date: $date",
                description?.let { "Description: $it" }
            ).joinToString(", ")
            return "$base. $details"
        }
        
        private fun buildDuplicateDetails(
            externalId: String?,
            amount: BigDecimal,
            date: LocalDateTime,
            description: String?
        ): Map<String, Any> {
            return mutableMapOf<String, Any>(
                "amount" to amount,
                "date" to date.toString()
            ).apply {
                externalId?.let { put("externalId", it) }
                description?.let { put("description", it) }
            }
        }
    }
}