package com.financetracker.exception.category

import com.financetracker.exception.DomainException

/**
 * Thrown when attempting to create a category that already exists for the user
 */
class CategoryAlreadyExistsException(
    userId: String,
    categoryName: String,
    categoryType: String? = null
) : DomainException(
    message = buildMessage(userId, categoryName, categoryType),
    code = "CATEGORY_ALREADY_EXISTS",
    details = buildDetails(userId, categoryName, categoryType)
) {
    companion object {
        private fun buildMessage(
            userId: String,
            categoryName: String,
            categoryType: String?
        ): String {
            return categoryType?.let {
                "Category '$categoryName' of type '$it' already exists for user '$userId'"
            } ?: "Category '$categoryName' already exists for user '$userId'"
        }
        
        private fun buildDetails(
            userId: String,
            categoryName: String,
            categoryType: String?
        ): Map<String, Any> {
            val details = mutableMapOf<String, Any>(
                "userId" to userId,
                "categoryName" to categoryName
            )
            categoryType?.let { details["categoryType"] = it }
            details["entityType"] = "CATEGORY"
            return details
        }
    }
}