package com.finance.tracker.application.service.budgets

import com.finance.tracker.domain.repositories.BudgetRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class DeleteBudgetService(
    private val budgetRepository: BudgetRepository
) {
    
    @Transactional
    fun deleteBudget(userId: Long, budgetId: Long) {
        val budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            ?: throw IllegalArgumentException("Budget not found or doesn't belong to user")
        
        budgetRepository.delete(budget)
    }
    
    @Transactional
    fun deleteMultipleBudgets(userId: Long, budgetIds: List<Long>) {
        budgetIds.forEach { budgetId ->
            deleteBudget(userId, budgetId)
        }
    }
    
    @Transactional
    fun deleteAllBudgetsForCategory(userId: Long, categoryId: Long) {
        val budgets = budgetRepository.findAllByUserIdAndCategoryId(userId, categoryId)
        
        if (budgets.isEmpty()) {
            throw IllegalArgumentException("No budgets found for this category")
        }
        
        budgetRepository.deleteAll(budgets)
    }
    
    @Transactional
    fun deleteInactiveBudgets(userId: Long) {
        val inactiveBudgets = budgetRepository.findAllByUserIdAndIsActive(userId, false)
        
        if (inactiveBudgets.isEmpty()) {
            return
        }
        
        budgetRepository.deleteAll(inactiveBudgets)
    }
    
    @Transactional
    fun deleteExpiredBudgets(userId: Long) {
        val expiredBudgets = budgetRepository.findExpiredBudgets(userId)
        
        if (expiredBudgets.isEmpty()) {
            return
        }
        
        budgetRepository.deleteAll(expiredBudgets)
    }
}