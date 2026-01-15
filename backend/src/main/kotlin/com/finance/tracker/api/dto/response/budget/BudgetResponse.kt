// src/main/kotlin/com/finance/tracker/api/dto/response/budget/BudgetResponse.kt
package com.finance.tracker.api.dto.response.budget

import com.finance.tracker.domain.entities.Budget
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class BudgetResponse(
    val id: UUID,
    val categoryId: UUID,
    val categoryName: String,
    val amount: BigDecimal,
    val month: Int,
    val year: Int,
    val spent: BigDecimal,
    val remaining: BigDecimal,
    val percentageUsed: Double,
    val notificationThreshold: Int,
    val isOverBudget: Boolean,
    val notes: String? = null,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    companion object {
        fun fromBudget(budget: Budget, spent: BigDecimal = BigDecimal.ZERO): BudgetResponse {
            val percentageUsed = if (budget.amount.compareTo(BigDecimal.ZERO) > 0) {
                spent.divide(budget.amount, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
            } else 0.0
            
            return BudgetResponse(
                id = budget.id!!,
                categoryId = budget.category.id!!,
                categoryName = budget.category.name,
                amount = budget.amount,
                month = budget.month,
                year = budget.year,
                spent = spent,
                remaining = budget.amount.subtract(spent),
                percentageUsed = percentageUsed,
                notificationThreshold = budget.notificationThreshold,
                isOverBudget = spent > budget.amount,
                notes = budget.notes,
                createdAt = budget.createdAt,
                updatedAt = budget.updatedAt
            )
        }
    }
}