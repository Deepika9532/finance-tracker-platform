package com.financetracker.exception.validation

import com.financetracker.exception.DomainException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeParseException

/**
 * Thrown when date validation fails
 */
class InvalidDateException(
    date: String,
    reason: String
) : ValidationException(
    message = "Invalid date: $date. Reason: $reason",
    code = "INVALID_DATE",
    details = buildDetails(date, reason)
) {
    companion object {
        private fun buildDetails(date: String, reason: String): Map<String, Any> {
            return mapOf(
                "date" to date,
                "reason" to reason,
                "expectedFormat" to "ISO 8601 (YYYY-MM-DD or YYYY-MM-DDTHH:mm:ss)",
                "suggestion" to "Use a valid date format"
            )
        }
        
        fun parseError(date: String, cause: DateTimeParseException): InvalidDateException {
            return InvalidDateException(
                date = date,
                reason = "Failed to parse date. ${cause.message}"
            )
        }
        
        fun futureNotAllowed(date: LocalDate): InvalidDateException {
            return InvalidDateException(
                date = date.toString(),
                reason = "Date cannot be in the future"
            )
        }
        
        fun pastNotAllowed(date: LocalDate): InvalidDateException {
            return InvalidDateException(
                date = date.toString(),
                reason = "Date cannot be in the past"
            )
        }
        
        fun tooOld(date: LocalDate, maxYears: Int): InvalidDateException {
            val maxAllowed = LocalDate.now().minusYears(maxYears.toLong())
            return InvalidDateException(
                date = date.toString(),
                reason = "Date cannot be older than $maxYears years. Maximum allowed: $maxAllowed"
            )
        }
        
        fun invalidRange(startDate: LocalDate, endDate: LocalDate): InvalidDateException {
            return InvalidDateException(
                date = "$startDate to $endDate",
                reason = "Start date must be before end date"
            )
        }
        
        fun invalidFormat(date: String, expectedFormat: String): InvalidDateException {
            return InvalidDateException(
                date = date,
                reason = "Invalid date format. Expected: $expectedFormat"
            )
        }
        
        fun holiday(date: LocalDate, holidayName: String): InvalidDateException {
            return InvalidDateException(
                date = date.toString(),
                reason = "Date is a holiday: $holidayName. Operations not allowed."
            )
        }
        
        fun weekend(date: LocalDate): InvalidDateException {
            return InvalidDateException(
                date = date.toString(),
                reason = "Date falls on a weekend. Operations not allowed."
            )
        }
        
        fun businessHoursOnly(dateTime: LocalDateTime): InvalidDateException {
            return InvalidDateException(
                date = dateTime.toString(),
                reason = "Time is outside business hours (9 AM - 5 PM)"
            )
        }
    }
}