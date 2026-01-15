package com.finance.tracker.application.service.budgets

import com.finance.tracker.api.dto.response.budget.BudgetProgressResponse
import com.finance.tracker.api.dto.response.budget.BudgetSummaryResponse
import com.finance.tracker.domain.repositories.BudgetRepository
import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.domain.repositories.CategoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

@Service
class BudgetProgressService(
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) {
    
    @Transactional(readOnly = true)
    fun getBudgetProgress(userId: Long, budgetId: Long): BudgetProgressResponse {
        val budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            ?: throw IllegalArgumentException("Budget not found or doesn't belong to user")
        
        // Get transactions for the budget period
        val transactions = if (budget.categoryId != null) {
            transactionRepository.findByUserIdAndCategoryIdAndDateBetween(
                userId = userId,
                categoryId = budget.categoryId,
                startDate = budget.startDate,
                endDate = budget.endDate,
                pageable = null
            ).content.filter { it.type == "EXPENSE" }
        } else {
            transactionRepository.findByUserIdAndDateBetween(
                userId = userId,
                startDate = budget.startDate,
                endDate = budget.endDate,
                pageable = null
            ).content.filter { it.type == "EXPENSE" }
        }
        
        val spent = transactions.sumOf { it.amount }
        val remaining = budget.amount - spent
        val percentageUsed = if (budget.amount > BigDecimal.ZERO) {
            (spent / budget.amount * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        val isOverBudget = spent > budget.amount
        val isNearLimit = percentageUsed >= budget.alertThreshold.toBigDecimal()
        
        val categoryName = budget.categoryId?.let { categoryId ->
            categoryRepository.findById(categoryId).orElse(null)?.name ?: "All Categories"
        } ?: "All Categories"
        
        return BudgetProgressResponse(
            budgetId = budget.id!!,
            budgetName = budget.name,
            categoryName = categoryName,
            period = budget.period,
            startDate = budget.startDate,
            endDate = budget.endDate,
            budgetAmount = budget.amount,
            spent = spent,
            remaining = remaining,
            percentageUsed = percentageUsed,
            isOverBudget = isOverBudget,
            isNearLimit = isNearLimit,
            alertThreshold = budget.alertThreshold,
            transactionCount = transactions.size
        )
    }
    
    @Transactional(readOnly = true)
    fun getAllBudgetsProgress(userId: Long): List<BudgetProgressResponse> {
        val currentDate = LocalDate.now()
        val activeBudgets = budgetRepository.findByUserIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndIsActive(
            userId = userId,
            startDate = currentDate,
            endDate = currentDate,
            isActive = true
        )
        
        return activeBudgets.map { budget ->
            getBudgetProgress(userId, budget.id!!)
        }
    }
    
    @Transactional(readOnly = true)
    fun getBudgetSummary(userId: Long): BudgetSummaryResponse {
        val currentDate = LocalDate.now()
        val activeBudgets = budgetRepository.findByUserIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndIsActive(
            userId = userId,
            startDate = currentDate,
            endDate = currentDate,
            isActive = true
        )
        
        if (activeBudgets.isEmpty()) {
            return BudgetSummaryResponse(
                totalBudgets = 0,
                totalBudgetAmount = BigDecimal.ZERO,
                totalSpent = BigDecimal.ZERO,
                totalRemaining = BigDecimal.ZERO,
                overBudgetCount = 0,
                nearLimitCount = 0,
                averageUtilization = BigDecimal.ZERO
            )
        }
        
        val totalBudgetAmount = activeBudgets.sumOf { it.amount }
        var totalSpent = BigDecimal.ZERO
        var overBudgetCount = 0
        var nearLimitCount = 0
        
        activeBudgets.forEach { budget ->
            val progress = getBudgetProgress(userId, budget.id!!)
            totalSpent += progress.spent
            
            if (progress.isOverBudget) {
                overBudgetCount++
            }
            if (progress.isNearLimit && !progress.isOverBudget) {
                nearLimitCount++
            }
        }
        
        val totalRemaining = totalBudgetAmount - totalSpent
        val averageUtilization = if (totalBudgetAmount > BigDecimal.ZERO) {
            (totalSpent / totalBudgetAmount * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        return BudgetSummaryResponse(
            totalBudgets = activeBudgets.size,
            totalBudgetAmount = totalBudgetAmount,
            totalSpent = totalSpent,
            totalRemaining = totalRemaining,
            overBudgetCount = overBudgetCount,
            nearLimitCount = nearLimitCount,
            averageUtilization = averageUtilization
        )
    }
    
    @Transactional(readOnly = true)
    fun getOverBudgetAlerts(userId: Long): List<BudgetProgressResponse> {
        val allProgress = getAllBudgetsProgress(userId)
        
        return allProgress.filter { it.isOverBudget }
    }
    
    @Transactional(readOnly = true)
    fun getNearLimitAlerts(userId: Long): List<BudgetProgressResponse> {
        val allProgress = getAllBudgetsProgress(userId)
        
        return allProgress.filter { it.isNearLimit && !it.isOverBudget }
    }
    
    @Transactional(readOnly = true)
    fun getDailySpendingRate(userId: Long, budgetId: Long): BigDecimal {
        val budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            ?: throw IllegalArgumentException("Budget not found or doesn't belong to user")
        
        val progress = getBudgetProgress(userId, budgetId)
        
        val daysPassed = java.time.temporal.ChronoUnit.DAYS.between(
            budget.startDate,
            LocalDate.now()
        ).toInt() + 1
        
        return if (daysPassed > 0) {
            (progress.spent / daysPassed.toBigDecimal()).setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
    }
    
    @Transactional(readOnly = true)
    fun getProjectedSpending(userId: Long, budgetId: Long): BigDecimal {
        val budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            ?: throw IllegalArgumentException("Budget not found or doesn't belong to user")
        
        val dailyRate = getDailySpendingRate(userId, budgetId)
        
        val totalDays = java.time.temporal.ChronoUnit.DAYS.between(
            budget.startDate,
            budget.endDate
        ).toInt() + 1
        
        return (dailyRate * totalDays.toBigDecimal()).setScale(2, RoundingMode.HALF_UP)
    }
}