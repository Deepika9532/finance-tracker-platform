package com.financetracker.exception.category

import com.financetracker.exception.DomainException

/**
 * Thrown when attempting to delete or modify a category that is in use
 */
class CategoryInUseException(
    categoryId: String,
    usageCount: Int,
    usageType: String
) : DomainException(
    message = "Cannot modify category '$categoryId' as it is used in $usageCount $usageType",
    code = "CATEGORY_IN_USE",
    details = mapOf(
        "categoryId" to categoryId,
        "usageCount" to usageCount,
        "usageType" to usageType,
        "entityType" to "CATEGORY",
        "suggestion" to "Archive the category instead of deleting it"
    )
) {
    companion object {
        fun usedInTransactions(categoryId: String, transactionCount: Int): CategoryInUseException {
            return CategoryInUseException(
                categoryId = categoryId,
                usageCount = transactionCount,
                usageType = if (transactionCount == 1) "transaction" else "transactions"
            )
        }
        
        fun usedInBudgets(categoryId: String, budgetCount: Int): CategoryInUseException {
            return CategoryInUseException(
                categoryId = categoryId,
                usageCount = budgetCount,
                usageType = if (budgetCount == 1) "budget" else "budgets"
            )
        }
        
        fun usedInRecurringTransactions(categoryId: String, recurringCount: Int): CategoryInUseException {
            return CategoryInUseException(
                categoryId = categoryId,
                usageCount = recurringCount,
                usageType = if (recurringCount == 1) "recurring transaction" else "recurring transactions"
            )
        }
    }
}