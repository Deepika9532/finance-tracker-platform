package com.example.port.`in`.budget

import com.example.domain.Budget
import com.example.domain.BudgetPeriod
import com.example.repositories.BudgetRepository
import com.example.repositories.UserRepository
import com.example.repositories.TransactionRepository
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

interface GetBudgetsUseCase {
    fun getBudgets(query: GetBudgetsQuery): GetBudgetsResult
    fun getBudgetById(budgetId: Long, userId: Long): GetBudgetResult
    fun getBudgetStatus(budgetId: Long, userId: Long): BudgetStatus
    fun getAllBudgetsStatus(userId: Long): List<BudgetStatus>
}

@Component
class GetBudgetsUseCaseImpl(
    private val budgetRepository: BudgetRepository,
    private val userRepository: UserRepository,
    private val transactionRepository: TransactionRepository
) : GetBudgetsUseCase {
    
    @Transactional(readOnly = true)
    override fun getBudgets(query: GetBudgetsQuery): GetBudgetsResult {
        // Verify user exists
        if (!userRepository.existsById(query.userId)) {
            return GetBudgetsResult.Failure("User not found")
        }
        
        // Build filter criteria
        val budgets = when {
            query.categoryId != null && query.period != null && query.isActive != null -> {
                budgetRepository.findByUserIdAndCategoryIdAndPeriodAndIsActive(
                    query.userId,
                    query.categoryId,
                    query.period,
                    query.isActive,
                    query.limit,
                    query.offset
                )
            }
            query.categoryId != null && query.period != null -> {
                budgetRepository.findByUserIdAndCategoryIdAndPeriod(
                    query.userId,
                    query.categoryId,
                    query.period,
                    query.limit,
                    query.offset
                )
            }
            query.period != null && query.isActive != null -> {
                budgetRepository.findByUserIdAndPeriodAndIsActive(
                    query.userId,
                    query.period,
                    query.isActive,
                    query.limit,
                    query.offset
                )
            }
            query.categoryId != null -> {
                budgetRepository.findByUserIdAndCategoryId(
                    query.userId,
                    query.categoryId,
                    query.limit,
                    query.offset
                )
            }
            query.period != null -> {
                budgetRepository.findByUserIdAndPeriod(
                    query.userId,
                    query.period,
                    query.limit,
                    query.offset
                )
            }
            query.isActive != null -> {
                budgetRepository.findByUserIdAndIsActive(
                    query.userId,
                    query.isActive,
                    query.limit,
                    query.offset
                )
            }
            else -> {
                budgetRepository.findByUserId(
                    query.userId,
                    query.limit,
                    query.offset
                )
            }
        }
        
        val total = budgetRepository.countByUserId(query.userId)
        
        return GetBudgetsResult.Success(
            budgets = budgets,
            total = total,
            hasMore = (query.offset + budgets.size) < total
        )
    }
    
    @Transactional(readOnly = true)
    override fun getBudgetById(budgetId: Long, userId: Long): GetBudgetResult {
        val budget = budgetRepository.findById(budgetId).orElse(null)
            ?: return GetBudgetResult.Failure("Budget not found")
        
        if (budget.userId != userId) {
            return GetBudgetResult.Failure("You don't have permission to view this budget")
        }
        
        return GetBudgetResult.Success(budget)
    }
    
    @Transactional(readOnly = true)
    override fun getBudgetStatus(budgetId: Long, userId: Long): BudgetStatus {
        val budgetResult = getBudgetById(budgetId, userId)
        
        if (budgetResult is GetBudgetResult.Failure) {
            throw IllegalArgumentException(budgetResult.message)
        }
        
        val budget = (budgetResult as GetBudgetResult.Success).budget
        
        return calculateBudgetStatus(budget)
    }
    
    @Transactional(readOnly = true)
    override fun getAllBudgetsStatus(userId: Long): List<BudgetStatus> {
        val budgets = budgetRepository.findByUserIdAndIsActive(
            userId,
            true,
            limit = 100,
            offset = 0
        )
        
        return budgets.map { budget ->
            calculateBudgetStatus(budget)
        }
    }
    
    private fun calculateBudgetStatus(budget: Budget): BudgetStatus {
        // Get transactions for the budget period
        val transactions = if (budget.categoryId != null) {
            transactionRepository.findByUserIdAndCategoryIdAndTransactionDateBetween(
                budget.userId,
                budget.categoryId,
                budget.startDate,
                budget.endDate,
                limit = 10000,
                offset = 0
            )
        } else {
            transactionRepository.findByUserIdAndTransactionDateBetween(
                budget.userId,
                budget.startDate,
                budget.endDate,
                limit = 10000,
                offset = 0
            )
        }
        
        val spent = transactions.sumOf { it.amount }
        val remaining = budget.amount - spent
        val percentageUsed = if (budget.amount > BigDecimal.ZERO) {
            (spent / budget.amount * BigDecimal(100)).toDouble()
        } else {
            0.0
        }
        
        val status = when {
            percentageUsed >= 100 -> "EXCEEDED"
            percentageUsed >= budget.alertThreshold -> "WARNING"
            percentageUsed >= 50 -> "ON_TRACK"
            else -> "SAFE"
        }
        
        val daysRemaining = java.time.temporal.ChronoUnit.DAYS.between(
            LocalDateTime.now(),
            budget.endDate
        ).toInt()
        
        val projectedSpending = if (daysRemaining > 0) {
            val totalDays = java.time.temporal.ChronoUnit.DAYS.between(
                budget.startDate,
                budget.endDate
            ).toInt()
            val daysElapsed = totalDays - daysRemaining
            
            if (daysElapsed > 0) {
                spent / BigDecimal(daysElapsed) * BigDecimal(totalDays)
            } else {
                BigDecimal.ZERO
            }
        } else {
            spent
        }
        
        return BudgetStatus(
            budget = budget,
            spent = spent,
            remaining = remaining,
            percentageUsed = percentageUsed,
            status = status,
            daysRemaining = daysRemaining,
            projectedSpending = projectedSpending,
            isOverBudget = spent > budget.amount,
            shouldAlert = percentageUsed >= budget.alertThreshold
        )
    }
}

data class GetBudgetsQuery(
    val userId: Long,
    val categoryId: Long? = null,
    val period: BudgetPeriod? = null,
    val isActive: Boolean? = null,
    val limit: Int = 50,
    val offset: Int = 0
)

sealed class GetBudgetsResult {
    data class Success(
        val budgets: List<Budget>,
        val total: Int,
        val hasMore: Boolean
    ) : GetBudgetsResult()
    
    data class Failure(val message: String) : GetBudgetsResult()
}

sealed class GetBudgetResult {
    data class Success(val budget: Budget) : GetBudgetResult()
    data class Failure(val message: String) : GetBudgetResult()
}

data class BudgetStatus(
    val budget: Budget,
    val spent: BigDecimal,
    val remaining: BigDecimal,
    val percentageUsed: Double,
    val status: String, // SAFE, ON_TRACK, WARNING, EXCEEDED
    val daysRemaining: Int,
    val projectedSpending: BigDecimal,
    val isOverBudget: Boolean,
    val shouldAlert: Boolean
)