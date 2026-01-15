// src/main/kotlin/com/finance/tracker/application/mapper/BudgetMapper.kt
package com.finance.tracker.application.mapper

import com.finance.tracker.api.dto.request.budget.AddBudgetRequest
import com.finance.tracker.api.dto.request.budget.UpdateBudgetRequest
import com.finance.tracker.api.dto.response.budget.*
import com.finance.tracker.domain.entities.Budget
import com.finance.tracker.domain.entities.Category
import com.finance.tracker.domain.entities.User
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

@Component
class BudgetMapper : BaseMapper<AddBudgetRequest, Budget> {

    override fun toEntity(dto: AddBudgetRequest): Budget {
        return Budget(
            amount = dto.amount,
            month = dto.month,
            year = dto.year,
            notificationThreshold = dto.notificationThreshold,
            notes = dto.notes,
            category = Category(id = dto.categoryId), // Will be populated by service
            user = User() // Will be populated by service
        )
    }

    override fun toDto(entity: Budget): AddBudgetRequest {
        return AddBudgetRequest(
            categoryId = entity.category.id!!,
            amount = entity.amount,
            month = entity.month,
            year = entity.year,
            notificationThreshold = entity.notificationThreshold,
            notes = entity.notes
        )
    }

    fun toResponse(entity: Budget, spent: BigDecimal = BigDecimal.ZERO): BudgetResponse {
        val percentageUsed = if (entity.amount.compareTo(BigDecimal.ZERO) > 0) {
            spent.divide(entity.amount, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
        } else 0.0
        
        return BudgetResponse(
            id = entity.id!!,
            categoryId = entity.category.id!!,
            categoryName = entity.category.name,
            amount = entity.amount,
            month = entity.month,
            year = entity.year,
            spent = spent,
            remaining = entity.amount.subtract(spent),
            percentageUsed = percentageUsed,
            notificationThreshold = entity.notificationThreshold,
            isOverBudget = spent > entity.amount,
            notes = entity.notes,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toUpdateEntity(entity: Budget, request: UpdateBudgetRequest): Budget {
        return entity.copy(
            amount = request.amount ?: entity.amount,
            notificationThreshold = request.notificationThreshold ?: entity.notificationThreshold,
            notes = request.notes ?: entity.notes
        )
    }

    fun toProgressResponse(
        budgets: List<Budget>,
        spentByCategory: Map<UUID, BigDecimal>,
        month: Int,
        year: Int
    ): BudgetProgressResponse {
        val now = LocalDate.now()
        val daysInMonth = YearMonth.of(year, month).lengthOfMonth()
        val daysRemaining = daysInMonth - now.dayOfMonth
        
        val budgetProgress = budgets.map { budget ->
            val spent = spentByCategory[budget.category.id] ?: BigDecimal.ZERO
            val daysElapsed = now.dayOfMonth
            val dailyAverageSpent = if (daysElapsed > 0) {
                spent.divide(BigDecimal(daysElapsed), 2, java.math.RoundingMode.HALF_UP)
            } else BigDecimal.ZERO
            
            val dailyAverageAllowed = budget.amount.divide(BigDecimal(daysInMonth), 2, java.math.RoundingMode.HALF_UP)
            val projectedSpend = dailyAverageSpent.multiply(BigDecimal(daysInMonth))
            val isOnTrack = projectedSpend <= budget.amount
            
            BudgetProgress(
                budgetId = budget.id.toString(),
                categoryId = budget.category.id.toString(),
                categoryName = budget.category.name,
                budgetAmount = budget.amount,
                spentAmount = spent,
                remainingAmount = budget.amount.subtract(spent),
                percentageUsed = if (budget.amount.compareTo(BigDecimal.ZERO) > 0) {
                    spent.divide(budget.amount, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
                } else 0.0,
                dailyAverageSpent = dailyAverageSpent,
                dailyAverageAllowed = dailyAverageAllowed,
                daysRemaining = daysRemaining,
                projectedSpend = projectedSpend,
                isOnTrack = isOnTrack,
                trend = 0.0 // Would need historical data
            )
        }
        
        val totalBudget = budgets.sumOf { it.amount }
        val totalSpent = spentByCategory.values.sumOf { it }
        val totalRemaining = totalBudget.subtract(totalSpent)
        val overallPercentageUsed = if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
            totalSpent.divide(totalBudget, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
        } else 0.0
        
        val averageDailySpend = if (now.dayOfMonth > 0) {
            totalSpent.divide(BigDecimal(now.dayOfMonth), 2, java.math.RoundingMode.HALF_UP)
        } else BigDecimal.ZERO
        
        val projectedTotalSpend = averageDailySpend.multiply(BigDecimal(daysInMonth))
        val projectedOverspend = if (projectedTotalSpend > totalBudget) {
            projectedTotalSpend.subtract(totalBudget)
        } else BigDecimal.ZERO
        
        val estimatedSavings = totalBudget.subtract(projectedTotalSpend)
        
        val summary = BudgetSummary(
            totalBudget = totalBudget,
            totalSpent = totalSpent,
            totalRemaining = totalRemaining,
            overallPercentageUsed = overallPercentageUsed,
            averageDailySpend = averageDailySpend,
            daysUntilMonthEnd = daysRemaining,
            projectedOverspend = projectedOverspend,
            estimatedSavings = estimatedSavings
        )
        
        // Generate alerts
        val alerts = budgets.mapNotNull { budget ->
            val spent = spentByCategory[budget.category.id] ?: BigDecimal.ZERO
            val percentageUsed = if (budget.amount.compareTo(BigDecimal.ZERO) > 0) {
                spent.divide(budget.amount, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
            } else 0.0
            
            val projectedSpend = if (now.dayOfMonth > 0) {
                spent.divide(BigDecimal(now.dayOfMonth), 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal(daysInMonth))
            } else BigDecimal.ZERO
            
            when {
                spent > budget.amount -> BudgetAlert(
                    type = "OVER_BUDGET",
                    categoryId = budget.category.id.toString(),
                    categoryName = budget.category.name,
                    message = "You have exceeded your budget for ${budget.category.name}",
                    severity = "CRITICAL",
                    currentPercentage = percentageUsed,
                    threshold = budget.notificationThreshold.toDouble(),
                    recommendedAction = "Review recent expenses and adjust budget if necessary"
                )
                percentageUsed >= budget.notificationThreshold -> BudgetAlert(
                    type = "THRESHOLD_REACHED",
                    categoryId = budget.category.id.toString(),
                    categoryName = budget.category.name,
                    message = "You have reached ${percentageUsed.toInt()}% of your ${budget.category.name} budget",
                    severity = "WARNING",
                    currentPercentage = percentageUsed,
                    threshold = budget.notificationThreshold.toDouble(),
                    recommendedAction = "Monitor spending closely for the rest of the month"
                )
                projectedSpend > budget.amount -> BudgetAlert(
                    type = "PROJECTED_OVERSPEND",
                    categoryId = budget.category.id.toString(),
                    categoryName = budget.category.name,
                    message = "Based on current spending, you're projected to exceed your ${budget.category.name} budget",
                    severity = "WARNING",
                    currentPercentage = percentageUsed,
                    threshold = budget.notificationThreshold.toDouble(),
                    recommendedAction = "Consider reducing spending or adjusting your budget"
                )
                else -> null
            }
        }
        
        // Generate recommendations
        val recommendations = budgets.mapNotNull { budget ->
            val spent = spentByCategory[budget.category.id] ?: BigDecimal.ZERO
            val historicalAverage = spent // Would need actual historical data
            
            if (budget.amount.compareTo(historicalAverage.multiply(BigDecimal("1.2"))) < 0) {
                val recommendedAmount = historicalAverage.multiply(BigDecimal("1.2"))
                BudgetRecommendation(
                    categoryId = budget.category.id.toString(),
                    categoryName = budget.category.name,
                    currentAmount = budget.amount,
                    recommendedAmount = recommendedAmount,
                    adjustment = recommendedAmount.subtract(budget.amount),
                    reason = "Current budget is below historical spending patterns",
                    confidence = 0.8
                )
            } else null
        }
        
        return BudgetProgressResponse(
            month = month,
            year = year,
            budgets = budgetProgress,
            summary = summary,
            alerts = alerts,
            recommendations = recommendations
        )
    }
}