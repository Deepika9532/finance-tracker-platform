package com.finance.tracker.infrastructure.persistence.repository

import com.finance.tracker.infrastructure.persistence.entity.BudgetEntity
import com.finance.tracker.infrastructure.persistence.entity.BudgetEntity.BudgetPeriod
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import com.finance.tracker.infrastructure.persistence.entity.UserEntity

@Repository
interface BudgetJpaRepository : JpaRepository<BudgetEntity, UUID> {
    
    fun findByUser(user: UserEntity): List<BudgetEntity>
    
    fun findByUserAndIsActive(user: UserEntity, isActive: Boolean): List<BudgetEntity>
    
    fun findByCategory(categoryId: UUID): List<BudgetEntity>
    
    fun findByUserAndPeriodType(user: UserEntity, periodType: BudgetPeriod): List<BudgetEntity>
    
    @Query("SELECT b FROM BudgetEntity b WHERE b.user = :user " +
           "AND b.startDate <= :currentDate AND b.endDate >= :currentDate")
    fun findActiveBudgetsByUserAndDate(
        @Param("user") user: UserEntity,
        @Param("currentDate") currentDate: Instant
    ): List<BudgetEntity>
    
    @Query("SELECT b FROM BudgetEntity b WHERE b.user = :user " +
           "AND b.category.id = :categoryId " +
           "AND b.startDate <= :currentDate AND b.endDate >= :currentDate " +
           "AND b.isActive = true")
    fun findActiveBudgetByUserAndCategoryIdAndDate(
        @Param("user") user: UserEntity,
        @Param("categoryId") categoryId: UUID,
        @Param("currentDate") currentDate: Instant
    ): BudgetEntity?
    
    @Query("SELECT b FROM BudgetEntity b WHERE b.user = :user " +
           "AND b.category IS NULL " +
           "AND b.startDate <= :currentDate AND b.endDate >= :currentDate " +
           "AND b.isActive = true")
    fun findOverallBudgetByUserAndDate(
        @Param("user") user: UserEntity,
        @Param("currentDate") currentDate: Instant
    ): BudgetEntity?
    
    @Query("SELECT b FROM BudgetEntity b WHERE b.user = :user " +
           "AND b.endDate BETWEEN :startDate AND :endDate")
    fun findByUserAndEndDateBetween(
        @Param("user") user: UserEntity,
        @Param("startDate") startDate: Instant,
        @Param("endDate") endDate: Instant
    ): List<BudgetEntity>
    
    @Query("SELECT b FROM BudgetEntity b WHERE b.user = :user " +
           "AND (b.spentAmount / b.amount) * 100 >= b.alertThreshold " +
           "AND b.isActive = true")
    fun findBudgetsExceedingThresholdByUser(@Param("user") user: UserEntity): List<BudgetEntity>
    
    @Query("SELECT b FROM BudgetEntity b WHERE b.user = :user " +
           "AND b.spentAmount >= b.amount " +
           "AND b.isActive = true")
    fun findOverBudgetsByUser(@Param("user") user: UserEntity): List<BudgetEntity>
    
    @Modifying
    @Query("UPDATE BudgetEntity b SET b.spentAmount = :spentAmount WHERE b.id = :budgetId")
    fun updateSpentAmount(@Param("budgetId") budgetId: UUID, @Param("spentAmount") spentAmount: BigDecimal)
    
    @Modifying
    @Query("UPDATE BudgetEntity b SET b.isActive = false WHERE b.endDate < :currentDate AND b.isActive = true")
    fun deactivateExpiredBudgets(@Param("currentDate") currentDate: Instant)
    
    @Query("SELECT COUNT(b) FROM BudgetEntity b WHERE b.user = :user AND b.isActive = true")
    fun countActiveBudgetsByUser(@Param("user") user: UserEntity): Long
    
    @Query("SELECT b FROM BudgetEntity b WHERE b.user = :user " +
           "AND (LOWER(b.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(b.notes) LIKE LOWER(CONCAT('%', :searchTerm, '%')))"))
    fun searchBudgets(@Param("user") user: UserEntity, @Param("searchTerm") searchTerm: String): List<BudgetEntity>
}