package com.financetracker.exception.validation

import com.financetracker.exception.DomainException

/**
 * Thrown when category type validation fails
 */
class InvalidCategoryTypeException(
    categoryType: String,
    reason: String
) : ValidationException(
    message = "Invalid category type: $categoryType. Reason: $reason",
    code = "INVALID_CATEGORY_TYPE",
    details = buildDetails(categoryType, reason)
) {
    companion object {
        private fun buildDetails(categoryType: String, reason: String): Map<String, Any> {
            return mapOf(
                "categoryType" to categoryType,
                "reason" to reason,
                "suggestion" to "Use valid category types: INCOME, EXPENSE"
            )
        }
        
        fun invalidType(categoryType: String, allowedTypes: List<String>): InvalidCategoryTypeException {
            return InvalidCategoryTypeException(
                categoryType = categoryType,
                reason = "Invalid type. Allowed types: ${allowedTypes.joinToString(", ")}"
            ).apply {
                this.details?.plus("allowedTypes" to allowedTypes)
            }
        }
        
        fun parentChildMismatch(parentType: String, childType: String): InvalidCategoryTypeException {
            return InvalidCategoryTypeException(
                categoryType = childType,
                reason = "Child category type '$childType' must match parent category type '$parentType'"
            )
        }
        
        fun systemCategoryModification(categoryType: String): InvalidCategoryTypeException {
            return InvalidCategoryTypeException(
                categoryType = categoryType,
                reason = "System categories cannot be modified"
            )
        }
        
        fun reservedName(categoryType: String, reservedName: String): InvalidCategoryTypeException {
            return InvalidCategoryTypeException(
                categoryType = categoryType,
                reason = "Category name '$reservedName' is reserved for system use"
            )
        }
        
        fun duplicateInHierarchy(categoryType: String, parentId: String): InvalidCategoryTypeException {
            return InvalidCategoryTypeException(
                categoryType = categoryType,
                reason = "Duplicate category name under parent $parentId"
            )
        }
        
        fun maximumDepthExceeded(categoryType: String, maxDepth: Int): InvalidCategoryTypeException {
            return InvalidCategoryTypeException(
                categoryType = categoryType,
                reason = "Category hierarchy depth cannot exceed $maxDepth levels"
            )
        }
        
        fun circularReference(categoryType: String, categoryId: String): InvalidCategoryTypeException {
            return InvalidCategoryTypeException(
                categoryType = categoryType,
                reason = "Circular reference detected for category $categoryId"
            )
        }
    }
}