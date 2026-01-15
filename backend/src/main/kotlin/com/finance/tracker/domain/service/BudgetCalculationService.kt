package com.example.financeapp.domain.service

import com.example.financeapp.domain.model.Budget
import com.example.financeapp.domain.model.Transaction
import com.example.financeapp.domain.model.TransactionType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime
import javax.inject.Inject

class BudgetCalculationService @Inject constructor() {
    
    fun calculateBudgetProgress(
        budget: Budget,
        transactions: List<Transaction>
    ): BudgetProgress {
        val relevantTransactions = filterTransactionsForBudget(budget, transactions)
        val totalSpent = relevantTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        
        val remaining = budget.amount - totalSpent
        val percentageUsed = if (budget.amount > BigDecimal.ZERO) {
            (totalSpent.divide(budget.amount, 4, RoundingMode.HALF_UP) * BigDecimal(100))
                .setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        val status = determineBudgetStatus(percentageUsed)
        val daysRemaining = calculateDaysRemaining(budget)
        val averageDailySpending = calculateAverageDailySpending(budget, totalSpent)
        val projectedTotal = projectTotalSpending(budget, averageDailySpending)
        
        return BudgetProgress(
            budgetId = budget.id,
            allocated = budget.amount,
            spent = totalSpent,
            remaining = remaining,
            percentageUsed = percentageUsed,
            status = status,
            daysRemaining = daysRemaining,
            averageDailySpending = averageDailySpending,
            projectedTotal = projectedTotal,
            transactionCount = relevantTransactions.size
        )
    }
    
    private fun filterTransactionsForBudget(
        budget: Budget,
        transactions: List<Transaction>
    ): List<Transaction> {
        return transactions.filter { transaction ->
            transaction.date >= budget.startDate &&
            transaction.date <= budget.endDate &&
            (budget.categoryId == null || transaction.categoryId == budget.categoryId)
        }
    }
    
    private fun determineBudgetStatus(percentageUsed: BigDecimal): BudgetStatus {
        return when {
            percentageUsed >= BigDecimal(100) -> BudgetStatus.EXCEEDED
            percentageUsed >= BigDecimal(90) -> BudgetStatus.CRITICAL
            percentageUsed >= BigDecimal(75) -> BudgetStatus.WARNING
            else -> BudgetStatus.HEALTHY
        }
    }
    
    private fun calculateDaysRemaining(budget: Budget): Int {
        val now = LocalDateTime.now()
        return if (now > budget.endDate) {
            0
        } else {
            java.time.temporal.ChronoUnit.DAYS.between(now, budget.endDate).toInt()
        }
    }
    
    private fun calculateAverageDailySpending(budget: Budget, totalSpent: BigDecimal): BigDecimal {
        val now = LocalDateTime.now()
        val daysElapsed = java.time.temporal.ChronoUnit.DAYS.between(budget.startDate, now).toInt()
        
        return if (daysElapsed > 0) {
            totalSpent.divide(BigDecimal(daysElapsed), 2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
    }
    
    private fun projectTotalSpending(budget: Budget, averageDailySpending: BigDecimal): BigDecimal {
        val totalDays = java.time.temporal.ChronoUnit.DAYS.between(budget.startDate, budget.endDate)
        return averageDailySpending * BigDecimal(totalDays)
    }
    
    fun calculateRecommendedDailyBudget(
        budget: Budget,
        currentSpending: BigDecimal
    ): BigDecimal {
        val daysRemaining = calculateDaysRemaining(budget)
        val remaining = budget.amount - currentSpending
        
        return if (daysRemaining > 0 && remaining > BigDecimal.ZERO) {
            remaining.divide(BigDecimal(daysRemaining), 2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
    }
    
    fun compareBudgets(budgets: List<BudgetProgress>): BudgetComparison {
        val totalAllocated = budgets.sumOf { it.allocated }
        val totalSpent = budgets.sumOf { it.spent }
        val healthyCount = budgets.count { it.status == BudgetStatus.HEALTHY }
        val criticalCount = budgets.count { it.status in listOf(BudgetStatus.CRITICAL, BudgetStatus.EXCEEDED) }
        
        return BudgetComparison(
            totalBudgets = budgets.size,
            totalAllocated = totalAllocated,
            totalSpent = totalSpent,
            healthyCount = healthyCount,
            criticalCount = criticalCount,
            mostOverspent = budgets.filter { it.remaining < BigDecimal.ZERO }
                .maxByOrNull { it.remaining.abs() },
            mostUnderspent = budgets.filter { it.remaining > BigDecimal.ZERO }
                .maxByOrNull { it.remaining }
        )
    }
}

data class BudgetProgress(
    val budgetId: String,
    val allocated: BigDecimal,
    val spent: BigDecimal,
    val remaining: BigDecimal,
    val percentageUsed: BigDecimal,
    val status: BudgetStatus,
    val daysRemaining: Int,
    val averageDailySpending: BigDecimal,
    val projectedTotal: BigDecimal,
    val transactionCount: Int
)

enum class BudgetStatus {
    HEALTHY,
    WARNING,
    CRITICAL,
    EXCEEDED
}

data class BudgetComparison(
    val totalBudgets: Int,
    val totalAllocated: BigDecimal,
    val totalSpent: BigDecimal,
    val healthyCount: Int,
    val criticalCount: Int,
    val mostOverspent: BudgetProgress?,
    val mostUnderspent: BudgetProgress?
)