package com.financetracker.exception.budget

import com.financetracker.exception.DomainException
import java.time.LocalDate
import java.time.Period

/**
 * Thrown when a budget period is invalid
 */
class InvalidBudgetPeriodException(
    message: String,
    code: String = "INVALID_BUDGET_PERIOD",
    details: Map<String, Any>? = null
) : DomainException(message, code, details) {
    
    companion object {
        fun invalidDateRange(startDate: LocalDate, endDate: LocalDate): InvalidBudgetPeriodException {
            return InvalidBudgetPeriodException(
                message = "Invalid budget period: end date ($endDate) must be after start date ($startDate)",
                code = "INVALID_DATE_RANGE",
                details = mapOf(
                    "startDate" to startDate.toString(),
                    "endDate" to endDate.toString()
                )
            )
        }
        
        fun periodTooLong(startDate: LocalDate, endDate: LocalDate, maxMonths: Int): InvalidBudgetPeriodException {
            val period = Period.between(startDate, endDate)
            val months = period.months + period.years * 12
            
            return InvalidBudgetPeriodException(
                message = "Budget period cannot exceed $maxMonths months. " +
                          "Requested period: $months months ($startDate to $endDate)",
                code = "PERIOD_TOO_LONG",
                details = mapOf(
                    "startDate" to startDate.toString(),
                    "endDate" to endDate.toString(),
                    "requestedMonths" to months,
                    "maxMonths" to maxMonths
                )
            )
        }
        
        fun overlappingPeriod(existingStart: LocalDate, existingEnd: LocalDate): InvalidBudgetPeriodException {
            return InvalidBudgetPeriodException(
                message = "Budget period overlaps with existing budget ($existingStart to $existingEnd)",
                code = "OVERLAPPING_PERIOD",
                details = mapOf(
                    "existingStart" to existingStart.toString(),
                    "existingEnd" to existingEnd.toString()
                )
            )
        }
    }
}