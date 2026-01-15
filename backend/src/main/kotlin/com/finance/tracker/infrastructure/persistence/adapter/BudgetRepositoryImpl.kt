// src/main/kotlin/com/finance/tracker/infrastructure/persistence/adapter/BudgetRepositoryImpl.kt
package com.finance.tracker.infrastructure.persistence.adapter

import com.finance.tracker.domain.entities.Budget
import com.finance.tracker.domain.repository.BudgetRepository
import com.finance.tracker.infrastructure.persistence.entity.BudgetEntity
import com.finance.tracker.infrastructure.persistence.entity.UserEntity
import com.finance.tracker.infrastructure.persistence.mapper.BudgetMapper
import com.finance.tracker.infrastructure.persistence.repository.BudgetJpaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Repository
class BudgetRepositoryImpl(
    private val budgetJpaRepository: BudgetJpaRepository,
    private val userJpaRepository: com.finance.tracker.infrastructure.persistence.repository.UserJpaRepository,
    private val budgetMapper: BudgetMapper
) : BudgetRepository {
    
    override suspend fun save(budget: Budget): Budget = withContext(Dispatchers.IO) {
        val entity = budgetMapper.toEntity(budget)
        val savedEntity = budgetJpaRepository.save(entity)
        budgetMapper.toDomain(savedEntity)
    }
    
    override suspend fun findById(id: UUID): Budget? = withContext(Dispatchers.IO) {
        budgetJpaRepository.findById(id)
            .map { budgetMapper.toDomain(it) }
            .orElse(null)
    }
    
    override suspend fun findByUserId(userId: UUID): List<Budget> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        budgetJpaRepository.findByUser(user)
            .map { budgetMapper.toDomain(it) }
    }
    
    override suspend fun findActiveByUserId(userId: UUID): List<Budget> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        budgetJpaRepository.findByUserAndIsActive(user, true)
            .map { budgetMapper.toDomain(it) }
    }
    
    override suspend fun findByUserIdAndCategory(
        userId: UUID,
        categoryId: UUID
    ): List<Budget> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        budgetJpaRepository.findByUserAndCategoryId(user, categoryId)
            .map { budgetMapper.toDomain(it) }
    }
    
    override suspend fun findByUserIdAndPeriod(
        userId: UUID,
        period: Budget.BudgetPeriod
    ): List<Budget> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val budgetPeriod = BudgetEntity.BudgetPeriod.valueOf(period.name)
        budgetJpaRepository.findByUserAndPeriod(user, budgetPeriod)
            .map { budgetMapper.toDomain(it) }
    }
    
    override suspend fun findCurrentBudgets(
        userId: UUID,
        currentDate: LocalDate
    ): List<Budget> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        budgetJpaRepository.findCurrentBudgets(user, currentDate)
            .map { budgetMapper.toDomain(it) }
    }
    
    override suspend fun findByDateRange(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<Budget> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        budgetJpaRepository.findByUserAndDateRange(user, startDate, endDate)
            .map { budgetMapper.toDomain(it) }
    }
    
    override suspend fun findOverspentBudgets(userId: UUID): List<Budget> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        budgetJpaRepository.findOverspentBudgets(user)
            .map { budgetMapper.toDomain(it) }
    }
    
    override suspend fun findBudgetsNearingLimit(
        userId: UUID,
        thresholdPercentage: Double
    ): List<Budget> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        budgetJpaRepository.findBudgetsNearingLimit(user, thresholdPercentage)
            .map { budgetMapper.toDomain(it) }
    }
    
    override suspend fun getTotalBudgetAmount(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        budgetJpaRepository.getTotalBudgetAmount(user, startDate, endDate) 
            ?: BigDecimal.ZERO
    }
    
    override suspend fun getTotalSpentAmount(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        budgetJpaRepository.getTotalSpentAmount(user, startDate, endDate) 
            ?: BigDecimal.ZERO
    }
    
    override suspend fun getBudgetUtilization(
        userId: UUID,
        budgetId: UUID
    ): BudgetRepository.BudgetUtilization = withContext(Dispatchers.IO) {
        val budget = budgetJpaRepository.findById(budgetId)
            .orElseThrow { com.finance.tracker.domain.exception.BudgetNotFoundException.byId(budgetId.toString()) }
        
        val utilizationData = budgetJpaRepository.getBudgetUtilization(budget)
        
        if (utilizationData.isNotEmpty() && utilizationData[0] != null) {
            val totalBudget = (utilizationData[0] as Number).toBigDecimal()
            val totalSpent = (utilizationData[1] as Number).toBigDecimal()
            val remainingAmount = (utilizationData[2] as Number).toBigDecimal()
            val utilizationPercentage = (utilizationData[3] as Number).toDouble()
            
            BudgetRepository.BudgetUtilization(
                budgetAmount = totalBudget,
                spentAmount = totalSpent,
                remainingAmount = remainingAmount,
                utilizationPercentage = utilizationPercentage,
                isOverspent = totalSpent > totalBudget
            )
        } else {
            BudgetRepository.BudgetUtilization(
                budgetAmount = budget.amount,
                spentAmount = BigDecimal.ZERO,
                remainingAmount = budget.amount,
                utilizationPercentage = 0.0,
                isOverspent = false
            )
        }
    }
    
    override suspend fun getBudgetSummary(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): Map<String, BudgetRepository.BudgetUtilization> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val budgets = budgetJpaRepository.findByUserAndDateRange(user, startDate, endDate)
        
        budgets.associate { budget ->
            val categoryName = budget.category?.name ?: "Uncategorized"
            val utilization = getBudgetUtilization(userId, budget.id)
            categoryName to utilization
        }
    }
    
    override suspend fun getAverageBudgetUtilization(
        userId: UUID,
        monthsBack: Int
    ): Double = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val endDate = LocalDate.now()
        val startDate = endDate.minusMonths(monthsBack.toLong())
        
        budgetJpaRepository.getAverageBudgetUtilization(user, startDate, endDate) ?: 0.0
    }
    
    override suspend fun findRecurringBudgets(userId: UUID): List<Budget> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        budgetJpaRepository.findByUserAndIsRecurring(user, true)
            .map { budgetMapper.toDomain(it) }
    }
    
    override suspend fun update(budget: Budget): Budget = withContext(Dispatchers.IO) {
        val entity = budgetMapper.toEntity(budget)
        val updatedEntity = budgetJpaRepository.save(entity)
        budgetMapper.toDomain(updatedEntity)
    }
    
    override suspend fun updateSpentAmount(
        budgetId: UUID,
        spentAmount: BigDecimal
    ): Boolean = withContext(Dispatchers.IO) {
        val budget = budgetJpaRepository.findById(budgetId).orElse(null)
        if (budget != null) {
            budget.spentAmount = spentAmount
            budget.updatedAt = java.time.Instant.now()
            budgetJpaRepository.save(budget)
            true
        } else {
            false
        }
    }
    
    override suspend fun delete(id: UUID): Boolean = withContext(Dispatchers.IO) {
        if (budgetJpaRepository.existsById(id)) {
            budgetJpaRepository.deleteById(id)
            true
        } else {
            false
        }
    }
    
    override suspend fun deleteAllByUserId(userId: UUID): Boolean = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val count = budgetJpaRepository.deleteByUser(user)
        count > 0
    }
    
    override suspend fun deactivateBudget(budgetId: UUID): Boolean = withContext(Dispatchers.IO) {
        val budget = budgetJpaRepository.findById(budgetId).orElse(null)
        if (budget != null) {
            budget.isActive = false
            budget.updatedAt = java.time.Instant.now()
            budgetJpaRepository.save(budget)
            true
        } else {
            false
        }
    }
    
    override suspend fun activateBudget(budgetId: UUID): Boolean = withContext(Dispatchers.IO) {
        val budget = budgetJpaRepository.findById(budgetId).orElse(null)
        if (budget != null) {
            budget.isActive = true
            budget.updatedAt = java.time.Instant.now()
            budgetJpaRepository.save(budget)
            true
        } else {
            false
        }
    }
    
    private fun getUserEntity(userId: UUID): UserEntity {
        return userJpaRepository.findById(userId)
            .orElseThrow { com.finance.tracker.domain.exception.UserNotFoundException.byId(userId.toString()) }
    }
}

// Mapper for Budget
@Component
class BudgetMapper(
    private val categoryMapper: CategoryMapper
) {
    
    fun toDomain(entity: BudgetEntity): Budget {
        return Budget(
            id = entity.id,
            userId = entity.user.id,
            category = entity.category?.let { categoryMapper.toDomain(it) },
            amount = com.finance.tracker.domain.valueobjects.Money(entity.amount),
            spentAmount = com.finance.tracker.domain.valueobjects.Money(entity.spentAmount),
            period = Budget.BudgetPeriod.valueOf(entity.period.name),
            startDate = entity.startDate,
            endDate = entity.endDate,
            isRecurring = entity.isRecurring,
            alertThreshold = entity.alertThreshold,
            isActive = entity.isActive,
            notes = entity.notes,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
    
    fun toEntity(budget: Budget): BudgetEntity {
        val user = userJpaRepository.findById(budget.userId)
            .orElseThrow { com.finance.tracker.domain.exception.UserNotFoundException.byId(budget.userId.toString()) }
        
        val category = budget.category?.let {
            categoryJpaRepository.findById(it.id)
                .orElseThrow { com.finance.tracker.domain.exception.CategoryNotFoundException.byId(it.id.toString()) }
        }
        
        return BudgetEntity(
            id = budget.id,
            user = user,
            category = category,
            amount = budget.amount.value,
            spentAmount = budget.spentAmount.value,
            period = BudgetEntity.BudgetPeriod.valueOf(budget.period.name),
            startDate = budget.startDate,
            endDate = budget.endDate,
            isRecurring = budget.isRecurring,
            alertThreshold = budget.alertThreshold,
            isActive = budget.isActive,
            notes = budget.notes,
            createdAt = budget.createdAt,
            updatedAt = budget.updatedAt
        )
    }
    
    @Autowired
    private lateinit var userJpaRepository: com.finance.tracker.infrastructure.persistence.repository.UserJpaRepository
    
    @Autowired
    private lateinit var categoryJpaRepository: com.finance.tracker.infrastructure.persistence.repository.CategoryJpaRepository
}