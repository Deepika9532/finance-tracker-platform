package com.financetracker.exception.category

import com.financetracker.exception.DomainException

/**
 * Thrown when a category is invalid (e.g., invalid type, invalid parent)
 */
class InvalidCategoryException(
    message: String,
    code: String = "INVALID_CATEGORY",
    details: Map<String, Any>? = null
) : DomainException(message, code, details) {
    
    companion object {
        fun invalidCategoryType(type: String, allowedTypes: List<String>): InvalidCategoryException {
            return InvalidCategoryException(
                message = "Invalid category type: '$type'. Allowed types: ${allowedTypes.joinToString(", ")}",
                code = "INVALID_CATEGORY_TYPE",
                details = mapOf(
                    "providedType" to type,
                    "allowedTypes" to allowedTypes
                )
            )
        }
        
        fun invalidParentCategory(parentId: String, reason: String): InvalidCategoryException {
            return InvalidCategoryException(
                message = "Invalid parent category '$parentId': $reason",
                code = "INVALID_PARENT_CATEGORY",
                details = mapOf(
                    "parentId" to parentId,
                    "reason" to reason
                )
            )
        }
        
        fun circularReference(categoryId: String, parentId: String): InvalidCategoryException {
            return InvalidCategoryException(
                message = "Circular reference detected: Category '$categoryId' cannot have parent '$parentId'",
                code = "CATEGORY_CIRCULAR_REFERENCE",
                details = mapOf(
                    "categoryId" to categoryId,
                    "parentId" to parentId,
                    "reason" to "Circular parent-child relationship"
                )
            )
        }
        
        fun systemCategoryModification(categoryId: String): InvalidCategoryException {
            return InvalidCategoryException(
                message = "Cannot modify system category '$categoryId'",
                code = "SYSTEM_CATEGORY_MODIFICATION",
                details = mapOf(
                    "categoryId" to categoryId,
                    "categoryType" to "SYSTEM",
                    "reason" to "System categories are read-only"
                )
            )
        }
        
        fun emptyName(): InvalidCategoryException {
            return InvalidCategoryException(
                message = "Category name cannot be empty",
                code = "EMPTY_CATEGORY_NAME"
            )
        }
        
        fun invalidIcon(icon: String): InvalidCategoryException {
            return InvalidCategoryException(
                message = "Invalid icon format: '$icon'",
                code = "INVALID_CATEGORY_ICON",
                details = mapOf("providedIcon" to icon)
            )
        }
    }
}