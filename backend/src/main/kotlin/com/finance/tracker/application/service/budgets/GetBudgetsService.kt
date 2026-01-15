package com.finance.tracker.application.service.budgets

import com.finance.tracker.api.dto.response.budget.BudgetResponse
import com.finance.tracker.application.mapper.BudgetMapper
import com.finance.tracker.domain.repositories.BudgetRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class GetBudgetsService(
    private val budgetRepository: BudgetRepository,
    private val budgetMapper: BudgetMapper
) {
    
    @Transactional(readOnly = true)
    fun getBudgetById(userId: Long, budgetId: Long): BudgetResponse {
        val budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            ?: throw IllegalArgumentException("Budget not found or doesn't belong to user")
        
        return budgetMapper.toDto(budget)
    }
    
    @Transactional(readOnly = true)
    fun getAllBudgets(
        userId: Long,
        categoryId: Long? = null,
        period: String? = null,
        isActive: Boolean? = null,
        page: Int = 0,
        size: Int = 20
    ): Page<BudgetResponse> {
        val pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.DESC, "startDate")
        )
        
        val budgets = when {
            categoryId != null && period != null && isActive != null -> {
                budgetRepository.findByUserIdAndCategoryIdAndPeriodAndIsActive(
                    userId, categoryId, period, isActive, pageable
                )
            }
            categoryId != null && period != null -> {
                budgetRepository.findByUserIdAndCategoryIdAndPeriod(
                    userId, categoryId, period, pageable
                )
            }
            categoryId != null && isActive != null -> {
                budgetRepository.findByUserIdAndCategoryIdAndIsActive(
                    userId, categoryId, isActive, pageable
                )
            }
            period != null && isActive != null -> {
                budgetRepository.findByUserIdAndPeriodAndIsActive(
                    userId, period, isActive, pageable
                )
            }
            categoryId != null -> {
                budgetRepository.findByUserIdAndCategoryId(userId, categoryId, pageable)
            }
            period != null -> {
                budgetRepository.findByUserIdAndPeriod(userId, period, pageable)
            }
            isActive != null -> {
                budgetRepository.findByUserIdAndIsActive(userId, isActive, pageable)
            }
            else -> {
                budgetRepository.findByUserId(userId, pageable)
            }
        }
        
        return budgets.map { budgetMapper.toDto(it) }
    }
    
    @Transactional(readOnly = true)
    fun getActiveBudgets(
        userId: Long,
        page: Int = 0,
        size: Int = 20
    ): Page<BudgetResponse> {
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startDate"))
        val budgets = budgetRepository.findByUserIdAndIsActive(userId, true, pageable)
        
        return budgets.map { budgetMapper.toDto(it) }
    }
    
    @Transactional(readOnly = true)
    fun getCurrentBudgets(
        userId: Long,
        currentDate: LocalDate = LocalDate.now()
    ): List<BudgetResponse> {
        val budgets = budgetRepository.findByUserIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndIsActive(
            userId = userId,
            startDate = currentDate,
            endDate = currentDate,
            isActive = true
        )
        
        return budgets.map { budgetMapper.toDto(it) }
    }
    
    @Transactional(readOnly = true)
    fun getBudgetsByCategory(
        userId: Long,
        categoryId: Long,
        page: Int = 0,
        size: Int = 20
    ): Page<BudgetResponse> {
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startDate"))
        val budgets = budgetRepository.findByUserIdAndCategoryId(userId, categoryId, pageable)
        
        return budgets.map { budgetMapper.toDto(it) }
    }
    
    @Transactional(readOnly = true)
    fun getBudgetsByPeriod(
        userId: Long,
        period: String,
        page: Int = 0,
        size: Int = 20
    ): Page<BudgetResponse> {
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startDate"))
        val budgets = budgetRepository.findByUserIdAndPeriod(userId, period, pageable)
        
        return budgets.map { budgetMapper.toDto(it) }
    }
}