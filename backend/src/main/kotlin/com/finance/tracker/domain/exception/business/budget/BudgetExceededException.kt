package com.financetracker.exception.budget

import com.financetracker.exception.DomainException
import java.math.BigDecimal

/**
 * Thrown when a transaction would exceed the budget limit
 */
class BudgetExceededException(
    budgetId: String,
    budgetName: String,
    categoryId: String,
    categoryName: String,
    currentSpent: BigDecimal,
    budgetLimit: BigDecimal,
    transactionAmount: BigDecimal
) : DomainException(
    message = "Budget '$budgetName' exceeded for category '$categoryName'. " +
              "Spent: $currentSpent/$budgetLimit, Transaction: $transactionAmount",
    code = "BUDGET_EXCEEDED",
    details = mapOf(
        "budgetId" to budgetId,
        "budgetName" to budgetName,
        "categoryId" to categoryId,
        "categoryName" to categoryName,
        "currentSpent" to currentSpent,
        "budgetLimit" to budgetLimit,
        "transactionAmount" to transactionAmount,
        "remaining" to budgetLimit.subtract(currentSpent),
        "exceededBy" to currentSpent.add(transactionAmount).subtract(budgetLimit),
        "isHardLimit" to true
    )
) {
    companion object {
        fun forCategory(
            budgetId: String,
            budgetName: String,
            categoryId: String,
            categoryName: String,
            currentSpent: BigDecimal,
            budgetLimit: BigDecimal,
            transactionAmount: BigDecimal,
            isHardLimit: Boolean = true
        ): BudgetExceededException {
            val code = if (isHardLimit) "BUDGET_EXCEEDED" else "BUDGET_WARNING"
            val messagePrefix = if (isHardLimit) "exceeded" else "nearing limit"
            
            return BudgetExceededException(
                budgetId = budgetId,
                budgetName = budgetName,
                categoryId = categoryId,
                categoryName = categoryName,
                currentSpent = currentSpent,
                budgetLimit = budgetLimit,
                transactionAmount = transactionAmount
            ).apply {
                this.details?.plus("isHardLimit" to isHardLimit)
            }
        }
    }
}