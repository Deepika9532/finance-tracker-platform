package com.financetracker.exception.budget

import com.financetracker.exception.DomainException
import java.time.LocalDate

/**
 * Thrown when attempting to use an inactive budget
 */
class BudgetInactiveException(
    budgetId: String,
    status: String,
    currentDate: LocalDate = LocalDate.now()
) : DomainException(
    message = "Budget '$budgetId' is not active. Current status: $status",
    code = "BUDGET_INACTIVE",
    details = mapOf(
        "budgetId" to budgetId,
        "status" to status,
        "currentDate" to currentDate.toString(),
        "allowedStatuses" to listOf("ACTIVE", "IN_PROGRESS")
    )
) {
    companion object {
        fun expired(budgetId: String, endDate: LocalDate): BudgetInactiveException {
            return BudgetInactiveException(
                budgetId = budgetId,
                status = "EXPIRED",
                currentDate = LocalDate.now()
            ).apply {
                this.details?.plus(
                    mapOf(
                        "endDate" to endDate.toString(),
                        "daysSinceExpiry" to Period.between(endDate, LocalDate.now()).days
                    )
                )
            }
        }
        
        fun notStarted(budgetId: String, startDate: LocalDate): BudgetInactiveException {
            return BudgetInactiveException(
                budgetId = budgetId,
                status = "NOT_STARTED",
                currentDate = LocalDate.now()
            ).apply {
                this.details?.plus(
                    mapOf(
                        "startDate" to startDate.toString(),
                        "daysUntilStart" to Period.between(LocalDate.now(), startDate).days
                    )
                )
            }
        }
    }
}