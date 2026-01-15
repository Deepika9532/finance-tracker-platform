// src/main/kotlin/com/finance/tracker/api/dto/response/category/CategoryResponse.kt
package com.finance.tracker.api.dto.response.category

import com.finance.tracker.domain.entities.Category
import java.time.Instant
import java.util.UUID

data class CategoryResponse(
    val id: UUID,
    val name: String,
    val description: String? = null,
    val type: String,
    val icon: String? = null,
    val color: String? = null,
    val isDefault: Boolean = false,
    val parentCategory: String? = null,
    val systemCategory: Boolean = false,
    val transactionCount: Long? = null,
    val totalAmount: Double? = null,
    val createdAt: Instant,
    val updatedAt: Instant? = null
) {
    companion object {
        fun fromCategory(category: Category): CategoryResponse {
            return CategoryResponse(
                id = category.id!!,
                name = category.name,
                description = category.description,
                type = category.type,
                icon = category.icon,
                color = category.color,
                isDefault = category.isDefault,
                parentCategory = category.parentCategory,
                systemCategory = category.systemCategory ?: false,
                createdAt = category.createdAt,
                updatedAt = category.updatedAt
            )
        }
    }
}