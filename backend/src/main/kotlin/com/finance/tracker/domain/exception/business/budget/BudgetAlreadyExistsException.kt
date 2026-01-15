package com.financetracker.exception.budget

import com.financetracker.exception.DomainException
import java.time.LocalDate

/**
 * Thrown when attempting to create a budget that already exists for the same period
 */
class BudgetAlreadyExistsException(
    userId: String,
    periodStart: LocalDate,
    periodEnd: LocalDate
) : DomainException(
    message = "Budget already exists for user $userId from $periodStart to $periodEnd",
    code = "BUDGET_ALREADY_EXISTS",
    details = mapOf(
        "userId" to userId,
        "periodStart" to periodStart.toString(),
        "periodEnd" to periodEnd.toString(),
        "period" to "$periodStart - $periodEnd"
    )
)