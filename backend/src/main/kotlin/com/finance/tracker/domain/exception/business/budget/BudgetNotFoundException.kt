package com.financetracker.exception.budget

import com.financetracker.exception.DomainException

/**
 * Thrown when a budget cannot be found by the provided identifier
 */
class BudgetNotFoundException(
    budgetId: String
) : DomainException(
    message = "Budget with ID '$budgetId' not found",
    code = "BUDGET_NOT_FOUND",
    details = mapOf(
        "budgetId" to budgetId,
        "entityType" to "BUDGET"
    )
) {
    constructor(budgetId: Long) : this(budgetId.toString())
    
    constructor(userId: String, month: Int, year: Int) : this("$userId-$month-$year") {
        // Additional constructor for month/year lookup
    }
}