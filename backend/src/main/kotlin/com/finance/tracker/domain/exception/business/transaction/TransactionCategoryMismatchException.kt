package com.financetracker.exception.transaction

import com.financetracker.exception.DomainException

/**
 * Thrown when a transaction category doesn't match the expected type (income/expense)
 */
class TransactionCategoryMismatchException(
    transactionType: String,
    categoryType: String,
    categoryId: String,
    categoryName: String
) : DomainException(
    message = "Category '$categoryName' (type: $categoryType) " +
              "cannot be used for $transactionType transactions",
    code = "TRANSACTION_CATEGORY_MISMATCH",
    details = mapOf(
        "transactionType" to transactionType,
        "categoryType" to categoryType,
        "categoryId" to categoryId,
        "categoryName" to categoryName
    )
) {
    companion object {
        fun expenseWithIncomeCategory(
            categoryId: String,
            categoryName: String
        ): TransactionCategoryMismatchException {
            return TransactionCategoryMismatchException(
                transactionType = "EXPENSE",
                categoryType = "INCOME",
                categoryId = categoryId,
                categoryName = categoryName
            )
        }
        
        fun incomeWithExpenseCategory(
            categoryId: String,
            categoryName: String
        ): TransactionCategoryMismatchException {
            return TransactionCategoryMismatchException(
                transactionType = "INCOME",
                categoryType = "EXPENSE",
                categoryId = categoryId,
                categoryName = categoryName
            )
        }
    }
}