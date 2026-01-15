package com.example.port.`in`.budget

import com.example.domain.Budget
import com.example.domain.BudgetPeriod
import com.example.repositories.BudgetRepository
import com.example.repositories.UserRepository
import com.example.repositories.CategoryRepository
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

interface AddBudgetUseCase {
    fun addBudget(command: AddBudgetCommand): AddBudgetResult
}

@Component
class AddBudgetUseCaseImpl(
    private val budgetRepository: BudgetRepository,
    private val userRepository: UserRepository,
    private val categoryRepository: CategoryRepository
) : AddBudgetUseCase {
    
    @Transactional
    override fun addBudget(command: AddBudgetCommand): AddBudgetResult {
        // Verify user exists
        if (!userRepository.existsById(command.userId)) {
            return AddBudgetResult.Failure("User not found")
        }
        
        // Validate command
        try {
            validateAddBudgetCommand(command)
        } catch (e: IllegalArgumentException) {
            return AddBudgetResult.Failure(e.message ?: "Invalid budget data")
        }
        
        // Verify category exists and belongs to user if categoryId is provided
        command.categoryId?.let { categoryId ->
            val category = categoryRepository.findById(categoryId).orElse(null)
            if (category == null) {
                return AddBudgetResult.Failure("Category not found")
            }
            if (category.userId != command.userId) {
                return AddBudgetResult.Failure("Category does not belong to user")
            }
        }
        
        // Check for duplicate budget (same category and period)
        command.categoryId?.let { categoryId ->
            if (budgetRepository.existsByUserIdAndCategoryIdAndPeriod(
                    command.userId,
                    categoryId,
                    command.period
                )
            ) {
                return AddBudgetResult.Failure(
                    "A budget already exists for this category and period"
                )
            }
        }
        
        // Calculate period dates
        val (startDate, endDate) = calculatePeriodDates(command.period, command.startDate)
        
        // Create budget
        val budget = Budget(
            userId = command.userId,
            categoryId = command.categoryId,
            name = command.name,
            amount = command.amount,
            period = command.period,
            startDate = startDate,
            endDate = endDate,
            alertThreshold = command.alertThreshold ?: 80,
            isActive = true,
            rollover = command.rollover ?: false,
            notes = command.notes,
            metadata = command.metadata ?: emptyMap(),
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        val savedBudget = budgetRepository.save(budget)
        
        return AddBudgetResult.Success(savedBudget)
    }
    
    private fun validateAddBudgetCommand(command: AddBudgetCommand) {
        require(command.name.isNotBlank()) {
            "Budget name is required"
        }
        
        require(command.name.length <= 200) {
            "Budget name cannot exceed 200 characters"
        }
        
        require(command.amount > BigDecimal.ZERO) {
            "Budget amount must be greater than zero"
        }
        
        require(command.amount <= BigDecimal("999999999.99")) {
            "Budget amount is too large"
        }
        
        command.alertThreshold?.let {
            require(it in 1..100) {
                "Alert threshold must be between 1 and 100"
            }
        }
        
        command.notes?.let {
            require(it.length <= 1000) {
                "Notes cannot exceed 1000 characters"
            }
        }
    }
    
    private fun calculatePeriodDates(
        period: BudgetPeriod,
        startDate: LocalDateTime?
    ): Pair<LocalDateTime, LocalDateTime> {
        val start = startDate ?: LocalDateTime.now()
        
        val end = when (period) {
            BudgetPeriod.DAILY -> start.plusDays(1)
            BudgetPeriod.WEEKLY -> start.plusWeeks(1)
            BudgetPeriod.MONTHLY -> start.plusMonths(1)
            BudgetPeriod.QUARTERLY -> start.plusMonths(3)
            BudgetPeriod.YEARLY -> start.plusYears(1)
            BudgetPeriod.CUSTOM -> start.plusMonths(1) // Default to 1 month for custom
        }
        
        return Pair(start, end)
    }
}

data class AddBudgetCommand(
    val userId: Long,
    val categoryId: Long? = null, // null for overall budget
    val name: String,
    val amount: BigDecimal,
    val period: BudgetPeriod,
    val startDate: LocalDateTime? = null,
    val alertThreshold: Int? = 80, // Percentage at which to send alerts
    val rollover: Boolean? = false, // Rollover unused budget to next period
    val notes: String? = null,
    val metadata: Map<String, Any>? = null
)

sealed class AddBudgetResult {
    data class Success(val budget: Budget) : AddBudgetResult()
    data class Failure(val message: String) : AddBudgetResult()
}