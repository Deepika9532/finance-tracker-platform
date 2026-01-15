package com.financetracker.exception.budget

import com.financetracker.exception.DomainException

/**
 * Thrown when a budget category doesn't match the user's transaction categories
 */
class BudgetCategoryMismatchException(
    budgetId: String,
    categoryId: String,
    userId: String
) : DomainException(
    message = "Category '$categoryId' does not belong to user '$userId' or is not active",
    code = "BUDGET_CATEGORY_MISMATCH",
    details = mapOf(
        "budgetId" to budgetId,
        "categoryId" to categoryId,
        "userId" to userId,
        "entityType" to "CATEGORY"
    )
) {
    companion object {
        fun forUser(
            budgetId: String,
            categoryId: String,
            userId: String,
            categoryName: String? = null
        ): BudgetCategoryMismatchException {
            val message = categoryName?.let { 
                "Category '$categoryName' ($categoryId) does not belong to user '$userId'"
            } ?: "Category '$categoryId' does not belong to user '$userId'"
            
            return BudgetCategoryMismatchException(
                budgetId = budgetId,
                categoryId = categoryId,
                userId = userId
            ).apply {
                this.message = message
                if (categoryName != null) {
                    this.details?.plus("categoryName" to categoryName)
                }
            }
        }
    }
}