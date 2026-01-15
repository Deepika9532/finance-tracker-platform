package com.finance.tracker.application.service.budgets

import com.finance.tracker.api.dto.request.budget.AddBudgetRequest
import com.finance.tracker.api.dto.response.budget.BudgetResponse
import com.finance.tracker.application.mapper.BudgetMapper
import com.finance.tracker.domain.entities.Budget
import com.finance.tracker.domain.repositories.BudgetRepository
import com.finance.tracker.domain.repositories.CategoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class AddBudgetService(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val budgetMapper: BudgetMapper
) {
    
    @Transactional
    fun addBudget(userId: Long, request: AddBudgetRequest): BudgetResponse {
        // Validate category belongs to user if provided
        request.categoryId?.let { categoryId ->
            categoryRepository.findByIdAndUserId(categoryId, userId)
                ?: throw IllegalArgumentException("Category not found or doesn't belong to user")
        }
        
        // Check for existing budget with same period and category
        val existingBudget = budgetRepository.findByUserIdAndCategoryIdAndPeriodAndStartDate(
            userId = userId,
            categoryId = request.categoryId,
            period = request.period,
            startDate = request.startDate
        )
        
        if (existingBudget != null) {
            throw IllegalArgumentException(
                "Budget already exists for this category and period"
            )
        }
        
        // Create budget
        val budget = Budget(
            userId = userId,
            name = request.name,
            amount = request.amount,
            categoryId = request.categoryId,
            period = request.period,
            startDate = request.startDate,
            endDate = request.endDate,
            alertThreshold = request.alertThreshold ?: 80,
            isActive = true,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        val savedBudget = budgetRepository.save(budget)
        
        return budgetMapper.toDto(savedBudget)
    }
    
    @Transactional
    fun addRecurringBudget(userId: Long, request: AddBudgetRequest): List<BudgetResponse> {
        // Validate category belongs to user if provided
        request.categoryId?.let { categoryId ->
            categoryRepository.findByIdAndUserId(categoryId, userId)
                ?: throw IllegalArgumentException("Category not found or doesn't belong to user")
        }
        
        val budgets = mutableListOf<Budget>()
        var currentStartDate = request.startDate
        
        // Create budgets for the next 12 periods
        repeat(12) {
            val endDate = when (request.period) {
                "MONTHLY" -> currentStartDate.plusMonths(1).minusDays(1)
                "WEEKLY" -> currentStartDate.plusWeeks(1).minusDays(1)
                "YEARLY" -> currentStartDate.plusYears(1).minusDays(1)
                else -> currentStartDate.plusMonths(1).minusDays(1)
            }
            
            val budget = Budget(
                userId = userId,
                name = request.name,
                amount = request.amount,
                categoryId = request.categoryId,
                period = request.period,
                startDate = currentStartDate,
                endDate = endDate,
                alertThreshold = request.alertThreshold ?: 80,
                isActive = true,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
            
            budgets.add(budget)
            
            // Move to next period
            currentStartDate = when (request.period) {
                "MONTHLY" -> currentStartDate.plusMonths(1)
                "WEEKLY" -> currentStartDate.plusWeeks(1)
                "YEARLY" -> currentStartDate.plusYears(1)
                else -> currentStartDate.plusMonths(1)
            }
        }
        
        val savedBudgets = budgetRepository.saveAll(budgets)
        
        return savedBudgets.map { budgetMapper.toDto(it) }
    }
}