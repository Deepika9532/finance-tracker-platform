// src/main/kotlin/com/finance/tracker/api/dto/response/budget/BudgetProgressResponse.kt
package com.finance.tracker.api.dto.response.budget

import java.math.BigDecimal
import java.time.LocalDate

data class BudgetProgressResponse(
    val month: Int,
    val year: Int,
    val budgets: List<BudgetProgress>,
    val summary: BudgetSummary,
    val alerts: List<BudgetAlert>,
    val recommendations: List<BudgetRecommendation>
)

data class BudgetProgress(
    val budgetId: String,
    val categoryId: String,
    val categoryName: String,
    val budgetAmount: BigDecimal,
    val spentAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val percentageUsed: Double,
    val dailyAverageSpent: BigDecimal,
    val dailyAverageAllowed: BigDecimal,
    val daysRemaining: Int,
    val projectedSpend: BigDecimal,
    val isOnTrack: Boolean,
    val trend: Double
)

data class BudgetSummary(
    val totalBudget: BigDecimal,
    val totalSpent: BigDecimal,
    val totalRemaining: BigDecimal,
    val overallPercentageUsed: Double,
    val averageDailySpend: BigDecimal,
    val daysUntilMonthEnd: Int,
    val projectedOverspend: BigDecimal,
    val estimatedSavings: BigDecimal
)

data class BudgetAlert(
    val type: String, // THRESHOLD_REACHED, OVER_BUDGET, PROJECTED_OVERSPEND
    val categoryId: String,
    val categoryName: String,
    val message: String,
    val severity: String, // INFO, WARNING, CRITICAL
    val currentPercentage: Double,
    val threshold: Double,
    val recommendedAction: String? = null
)

data class BudgetRecommendation(
    val categoryId: String,
    val categoryName: String,
    val currentAmount: BigDecimal,
    val recommendedAmount: BigDecimal,
    val adjustment: BigDecimal,
    val reason: String,
    val confidence: Double
)