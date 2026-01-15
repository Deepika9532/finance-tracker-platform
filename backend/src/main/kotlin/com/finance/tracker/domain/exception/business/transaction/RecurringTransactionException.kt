package com.financetracker.exception.transaction

import com.financetracker.exception.DomainException
import java.time.LocalDateTime

/**
 * Thrown for errors related to recurring transactions
 */
class RecurringTransactionException(
    message: String,
    code: String = "RECURRING_TRANSACTION_ERROR",
    details: Map<String, Any>? = null
) : DomainException(message, code, details) {
    
    companion object {
        fun scheduleInPast(startDate: LocalDateTime): RecurringTransactionException {
            return RecurringTransactionException(
                message = "Recurring transaction start date cannot be in the past. Date: $startDate",
                code = "INVALID_RECURRING_SCHEDULE",
                details = mapOf(
                    "startDate" to startDate.toString(),
                    "currentDate" to LocalDateTime.now().toString()
                )
            )
        }
        
        fun invalidFrequency(frequency: String): RecurringTransactionException {
            return RecurringTransactionException(
                message = "Invalid recurring frequency: $frequency",
                code = "INVALID_RECURRING_FREQUENCY",
                details = mapOf("frequency" to frequency)
            )
        }
        
        fun alreadyCompleted(recurringTransactionId: String): RecurringTransactionException {
            return RecurringTransactionException(
                message = "Recurring transaction $recurringTransactionId is already completed",
                code = "RECURRING_TRANSACTION_COMPLETED",
                details = mapOf("recurringTransactionId" to recurringTransactionId)
            )
        }
    }
}