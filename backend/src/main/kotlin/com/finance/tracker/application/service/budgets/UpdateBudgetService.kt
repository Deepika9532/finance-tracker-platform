package com.finance.tracker.application.service.budgets

import com.finance.tracker.api.dto.request.budget.UpdateBudgetRequest
import com.finance.tracker.api.dto.response.budget.BudgetResponse
import com.finance.tracker.application.mapper.BudgetMapper
import com.finance.tracker.domain.repositories.BudgetRepository
import com.finance.tracker.domain.repositories.CategoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class UpdateBudgetService(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val budgetMapper: BudgetMapper
) {
    
    @Transactional
    fun updateBudget(
        userId: Long,
        budgetId: Long,
        request: UpdateBudgetRequest
    ): BudgetResponse {
        val budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            ?: throw IllegalArgumentException("Budget not found or doesn't belong to user")
        
        // Validate category if being updated
        request.categoryId?.let { categoryId ->
            categoryRepository.findByIdAndUserId(categoryId, userId)
                ?: throw IllegalArgumentException("Category not found or doesn't belong to user")
        }
        
        // Update budget fields
        request.name?.let { budget.name = it }
        request.amount?.let { budget.amount = it }
        request.categoryId?.let { budget.categoryId = it }
        request.period?.let { budget.period = it }
        request.startDate?.let { budget.startDate = it }
        request.endDate?.let { budget.endDate = it }
        request.alertThreshold?.let { budget.alertThreshold = it }
        request.isActive?.let { budget.isActive = it }
        
        budget.updatedAt = LocalDateTime.now()
        
        val updatedBudget = budgetRepository.save(budget)
        
        return budgetMapper.toDto(updatedBudget)
    }
    
    @Transactional
    fun activateBudget(userId: Long, budgetId: Long): BudgetResponse {
        val budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            ?: throw IllegalArgumentException("Budget not found or doesn't belong to user")
        
        budget.isActive = true
        budget.updatedAt = LocalDateTime.now()
        
        val updatedBudget = budgetRepository.save(budget)
        
        return budgetMapper.toDto(updatedBudget)
    }
    
    @Transactional
    fun deactivateBudget(userId: Long, budgetId: Long): BudgetResponse {
        val budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            ?: throw IllegalArgumentException("Budget not found or doesn't belong to user")
        
        budget.isActive = false
        budget.updatedAt = LocalDateTime.now()
        
        val updatedBudget = budgetRepository.save(budget)
        
        return budgetMapper.toDto(updatedBudget)
    }
    
    @Transactional
    fun updateAlertThreshold(
        userId: Long,
        budgetId: Long,
        threshold: Int
    ): BudgetResponse {
        if (threshold < 0 || threshold > 100) {
            throw IllegalArgumentException("Alert threshold must be between 0 and 100")
        }
        
        val budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            ?: throw IllegalArgumentException("Budget not found or doesn't belong to user")
        
        budget.alertThreshold = threshold
        budget.updatedAt = LocalDateTime.now()
        
        val updatedBudget = budgetRepository.save(budget)
        
        return budgetMapper.toDto(updatedBudget)
    }
}