package com.financetracker.exception.category

import com.financetracker.exception.DomainException

/**
 * Thrown when a category cannot be found by the provided identifier
 */
class CategoryNotFoundException(
    categoryId: String? = null,
    userId: String? = null,
    categoryName: String? = null
) : DomainException(
    message = buildMessage(categoryId, userId, categoryName),
    code = "CATEGORY_NOT_FOUND",
    details = buildDetails(categoryId, userId, categoryName)
) {
    companion object {
        private fun buildMessage(
            categoryId: String?,
            userId: String?,
            categoryName: String?
        ): String {
            return when {
                categoryId != null && userId != null -> 
                    "Category with ID '$categoryId' not found for user '$userId'"
                categoryId != null -> 
                    "Category with ID '$categoryId' not found"
                userId != null && categoryName != null -> 
                    "Category '$categoryName' not found for user '$userId'"
                categoryName != null -> 
                    "Category '$categoryName' not found"
                else -> "Category not found"
            }
        }
        
        private fun buildDetails(
            categoryId: String?,
            userId: String?,
            categoryName: String?
        ): Map<String, Any> {
            val details = mutableMapOf<String, Any>()
            categoryId?.let { details["categoryId"] = it }
            userId?.let { details["userId"] = it }
            categoryName?.let { details["categoryName"] = it }
            details["entityType"] = "CATEGORY"
            return details
        }
    }
    
    constructor(categoryId: Long) : this(categoryId.toString())
    constructor(categoryId: Long, userId: String) : this(categoryId.toString(), userId)
}