package com.financetracker.exception.analytics

import com.financetracker.exception.DomainException
import java.time.LocalDate
import java.time.Period

/**
 * Thrown when an invalid date range is provided for analytics
 */
class InvalidDateRangeException(
    message: String,
    code: String = "INVALID_DATE_RANGE",
    details: Map<String, Any>? = null
) : DomainException(message, code, details) {
    
    companion object {
        fun startAfterEnd(startDate: LocalDate, endDate: LocalDate): InvalidDateRangeException {
            return InvalidDateRangeException(
                message = "Start date ($startDate) cannot be after end date ($endDate)",
                code = "START_DATE_AFTER_END",
                details = mapOf(
                    "startDate" to startDate.toString(),
                    "endDate" to endDate.toString(),
                    "validationRule" to "startDate <= endDate"
                )
            )
        }
        
        fun futureDateNotAllowed(date: LocalDate): InvalidDateRangeException {
            return InvalidDateRangeException(
                message = "Date cannot be in the future: $date",
                code = "FUTURE_DATE_NOT_ALLOWED",
                details = mapOf(
                    "providedDate" to date.toString(),
                    "currentDate" to LocalDate.now().toString(),
                    "validationRule" to "date <= currentDate"
                )
            )
        }
        
        fun dateTooFarInPast(date: LocalDate, maxYears: Int): InvalidDateRangeException {
            val maxAllowedDate = LocalDate.now().minusYears(maxYears.toLong())
            return InvalidDateRangeException(
                message = "Date cannot be more than $maxYears years in the past. " +
                         "Provided: $date, Maximum allowed: $maxAllowedDate",
                code = "DATE_TOO_FAR_IN_PAST",
                details = mapOf(
                    "providedDate" to date.toString(),
                    "maxAllowedDate" to maxAllowedDate.toString(),
                    "maxYearsBack" to maxYears,
                    "yearsDifference" to Period.between(date, LocalDate.now()).years
                )
            )
        }
        
        fun rangeTooShort(
            startDate: LocalDate,
            endDate: LocalDate,
            minDays: Int
        ): InvalidDateRangeException {
            val daysBetween = endDate.toEpochDay() - startDate.toEpochDay() + 1
            return InvalidDateRangeException(
                message = "Date range too short. Minimum $minDays days required, provided: $daysBetween days",
                code = "DATE_RANGE_TOO_SHORT",
                details = mapOf(
                    "startDate" to startDate.toString(),
                    "endDate" to endDate.toString(),
                    "providedDays" to daysBetween,
                    "requiredDays" to minDays,
                    "daysShort" to (minDays - daysBetween)
                )
            )
        }
        
        fun rangeTooLong(
            startDate: LocalDate,
            endDate: LocalDate,
            maxDays: Int
        ): InvalidDateRangeException {
            val daysBetween = endDate.toEpochDay() - startDate.toEpochDay() + 1
            return InvalidDateRangeException(
                message = "Date range too long. Maximum $maxDays days allowed, provided: $daysBetween days",
                code = "DATE_RANGE_TOO_LONG",
                details = mapOf(
                    "startDate" to startDate.toString(),
                    "endDate" to endDate.toString(),
                    "providedDays" to daysBetween,
                    "maxDays" to maxDays,
                    "daysOver" to (daysBetween - maxDays)
                )
            )
        }
        
        fun invalidMonthYear(month: Int, year: Int): InvalidDateRangeException {
            return InvalidDateRangeException(
                message = "Invalid month/year combination: Month $month, Year $year",
                code = "INVALID_MONTH_YEAR",
                details = mapOf(
                    "month" to month,
                    "year" to year,
                    "validMonths" to "1-12",
                    "validYears" to "2000-${LocalDate.now().year}"
                )
            )
        }
        
        fun quarterOutOfRange(quarter: Int, year: Int): InvalidDateRangeException {
            return InvalidDateRangeException(
                message = "Invalid quarter: Q$quarter $year. Quarter must be between 1-4",
                code = "INVALID_QUARTER",
                details = mapOf(
                    "quarter" to quarter,
                    "year" to year,
                    "validQuarters" to "1-4",
                    "validYears" to "2000-${LocalDate.now().year}"
                )
            )
        }
        
        fun unsupportedDateRangeType(rangeType: String): InvalidDateRangeException {
            return InvalidDateRangeException(
                message = "Unsupported date range type: $rangeType",
                code = "UNSUPPORTED_DATE_RANGE_TYPE",
                details = mapOf(
                    "providedType" to rangeType,
                    "supportedTypes" to listOf("DAILY", "WEEKLY", "MONTHLY", "QUARTERLY", "YEARLY", "CUSTOM"),
                    "suggestion" to "Use one of the supported range types"
                )
            )
        }
    }
}