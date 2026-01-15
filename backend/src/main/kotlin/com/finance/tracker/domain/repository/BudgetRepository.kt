package com.finance.tracker.domain.repository

import com.finance.tracker.domain.entities.Budget
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

/**
 * Repository interface for Budget entity.
 * Provides data access operations for budget management.
 */
@Repository
interface BudgetRepository : JpaRepository<Budget, Long>, JpaSpecificationExecutor<Budget> {
    
    // ========== Basic Queries ==========
    
    /**
     * Finds all budgets for a user.
     */
    fun findAllByUserId(userId: Long): List<Budget>
    
    /**
     * Finds active budgets for a user.
     */
    fun findAllByUserIdAndIsActiveTrue(userId: Long): List<Budget>
    
    /**
     * Finds budgets by user and category.
     */
    fun findAllByUserIdAndCategoryId(userId: Long, categoryId: Long): List<Budget>
    
    /**
     * Finds budget by user, category, month, and year.
     */
    fun findByUserIdAndCategoryIdAndMonthAndYear(
        userId: Long,
        categoryId: Long,
        month: Int,
        year: Int
    ): Optional<Budget>
    
    /**
     * Finds all budgets for a specific month and year.
     */
    fun findAllByUserIdAndMonthAndYear(
        userId: Long,
        month: Int,
        year: Int
    ): List<Budget>
    
    /**
     * Finds budgets for a specific year.
     */
    fun findAllByUserIdAndYear(userId: Long, year: Int): List<Budget>
    
    // ========== Status Queries ==========
    
    /**
     * Finds exceeded budgets.
     */
    fun findAllByUserIdAndIsExceededTrue(userId: Long): List<Budget>
    
    /**
     * Finds budgets in warning state.
     */
    fun findAllByUserIdAndIsWarningTrue(userId: Long): List<Budget>
    
    /**
     * Finds exceeded budgets for a specific period.
     */
    fun findAllByUserIdAndMonthAndYearAndIsExceededTrue(
        userId: Long,
        month: Int,
        year: Int
    ): List<Budget>
    
    /**
     * Finds budgets with warnings for a specific period.
     */
    fun findAllByUserIdAndMonthAndYearAndIsWarningTrue(
        userId: Long,
        month: Int,
        year: Int
    ): List<Budget>
    
    /**
     * Finds budgets with alerts enabled.
     */
    fun findAllByUserIdAndAlertsEnabledTrue(userId: Long): List<Budget>
    
    // ========== Utilization Queries ==========
    
    /**
     * Finds budgets with utilization percentage above threshold.
     */
    @Query("""
        SELECT b FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.isActive = true
        AND (b.spentAmount / b.amount.value * 100) >= :percentageThreshold
    """)
    fun findBudgetsAboveUtilization(
        @Param("userId") userId: Long,
        @Param("percentageThreshold") percentageThreshold: Double
    ): List<Budget>
    
    /**
     * Finds over-budget categories.
     */
    @Query("""
        SELECT b FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.month = :month 
        AND b.year = :year
        AND b.spentAmount > b.amount.value
        ORDER BY (b.spentAmount - b.amount.value) DESC
    """)
    fun findOverBudgetCategories(
        @Param("userId") userId: Long,
        @Param("month") month: Int,
        @Param("year") year: Int
    ): List<Budget>
    
    /**
     * Finds under-utilized budgets.
     */
    @Query("""
        SELECT b FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.month = :month 
        AND b.year = :year
        AND b.isActive = true
        AND (b.spentAmount / b.amount.value * 100) < :percentageThreshold
        ORDER BY (b.spentAmount / b.amount.value)
    """)
    fun findUnderUtilizedBudgets(
        @Param("userId") userId: Long,
        @Param("month") month: Int,
        @Param("year") year: Int,
        @Param("percentageThreshold") percentageThreshold: Double
    ): List<Budget>
    
    // ========== Aggregation Queries ==========
    
    /**
     * Calculates total budget amount for a period.
     */
    @Query("""
        SELECT COALESCE(SUM(b.amount.value), 0) 
        FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.month = :month 
        AND b.year = :year
        AND b.isActive = true
    """)
    fun calculateTotalBudgetAmount(
        @Param("userId") userId: Long,
        @Param("month") month: Int,
        @Param("year") year: Int
    ): Double
    
    /**
     * Calculates total spent amount for a period.
     */
    @Query("""
        SELECT COALESCE(SUM(b.spentAmount), 0) 
        FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.month = :month 
        AND b.year = :year
        AND b.isActive = true
    """)
    fun calculateTotalSpentAmount(
        @Param("userId") userId: Long,
        @Param("month") month: Int,
        @Param("year") year: Int
    ): Double
    
    /**
     * Gets budget summary for a period.
     */
    @Query("""
        SELECT new map(
            COUNT(b) as budgetCount,
            SUM(b.amount.value) as totalBudget,
            SUM(b.spentAmount) as totalSpent,
            SUM(b.amount.value - b.spentAmount) as totalRemaining,
            AVG(b.spentAmount / b.amount.value * 100) as averageUtilization,
            SUM(CASE WHEN b.isExceeded = true THEN 1 ELSE 0 END) as exceededCount,
            SUM(CASE WHEN b.isWarning = true THEN 1 ELSE 0 END) as warningCount
        )
        FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.month = :month 
        AND b.year = :year
        AND b.isActive = true
    """)
    fun getBudgetSummary(
        @Param("userId") userId: Long,
        @Param("month") month: Int,
        @Param("year") year: Int
    ): Map<String, Any>
    
    /**
     * Gets spending by category with budget comparison.
     */
    @Query("""
        SELECT new map(
            b.category.id as categoryId,
            b.category.name as categoryName,
            b.amount.value as budgetAmount,
            b.spentAmount as spentAmount,
            (b.amount.value - b.spentAmount) as remainingAmount,
            (b.spentAmount / b.amount.value * 100) as percentageUsed,
            b.isExceeded as isExceeded,
            b.isWarning as isWarning
        )
        FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.month = :month 
        AND b.year = :year
        AND b.isActive = true
        ORDER BY b.spentAmount DESC
    """)
    fun getSpendingVsBudget(
        @Param("userId") userId: Long,
        @Param("month") month: Int,
        @Param("year") year: Int
    ): List<Map<String, Any>>
    
    // ========== Trend Analysis ==========
    
    /**
     * Gets budget utilization trend over multiple months.
     */
    @Query("""
        SELECT new map(
            b.month as month,
            b.year as year,
            AVG(b.spentAmount / b.amount.value * 100) as averageUtilization,
            SUM(b.amount.value) as totalBudget,
            SUM(b.spentAmount) as totalSpent
        )
        FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.isActive = true
        GROUP BY b.year, b.month
        ORDER BY b.year DESC, b.month DESC
    """)
    fun getBudgetUtilizationTrend(
        @Param("userId") userId: Long
    ): List<Map<String, Any>>
    
    /**
     * Compares budget performance month-over-month.
     */
    @Query("""
        SELECT new map(
            b.category.id as categoryId,
            b.category.name as categoryName,
            b.spentAmount as currentSpent,
            (SELECT prev.spentAmount FROM Budget prev 
             WHERE prev.user.id = :userId 
             AND prev.category.id = b.category.id 
             AND prev.month = :previousMonth 
             AND prev.year = :previousYear) as previousSpent
        )
        FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.month = :currentMonth 
        AND b.year = :currentYear
        AND b.isActive = true
    """)
    fun compareBudgetPerformance(
        @Param("userId") userId: Long,
        @Param("currentMonth") currentMonth: Int,
        @Param("currentYear") currentYear: Int,
        @Param("previousMonth") previousMonth: Int,
        @Param("previousYear") previousYear: Int
    ): List<Map<String, Any>>
    
    // ========== Rollover Queries ==========
    
    /**
     * Finds budgets with rollover enabled.
     */
    fun findAllByUserIdAndRolloverEnabledTrue(userId: Long): List<Budget>
    
    /**
     * Finds budgets eligible for rollover (has remaining amount).
     */
    @Query("""
        SELECT b FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.month = :month 
        AND b.year = :year
        AND b.rolloverEnabled = true
        AND (b.amount.value - b.spentAmount) > 0
    """)
    fun findBudgetsEligibleForRollover(
        @Param("userId") userId: Long,
        @Param("month") month: Int,
        @Param("year") year: Int
    ): List<Budget>
    
    // ========== Statistics ==========
    
    /**
     * Counts budgets by user.
     */
    fun countByUserId(userId: Long): Long
    
    /**
     * Counts active budgets by user.
     */
    fun countByUserIdAndIsActiveTrue(userId: Long): Long
    
    /**
     * Counts exceeded budgets for a period.
     */
    fun countByUserIdAndMonthAndYearAndIsExceededTrue(
        userId: Long,
        month: Int,
        year: Int
    ): Long
    
    /**
     * Gets budget adherence rate.
     */
    @Query("""
        SELECT 
            (COUNT(CASE WHEN b.spentAmount <= b.amount.value THEN 1 END) * 100.0 / COUNT(*))
        FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.month = :month 
        AND b.year = :year
        AND b.isActive = true
    """)
    fun calculateBudgetAdherenceRate(
        @Param("userId") userId: Long,
        @Param("month") month: Int,
        @Param("year") year: Int
    ): Double?
    
    /**
     * Finds categories consistently over budget.
     */
    @Query("""
        SELECT new map(
            b.category.id as categoryId,
            b.category.name as categoryName,
            COUNT(b) as totalMonths,
            SUM(CASE WHEN b.isExceeded = true THEN 1 ELSE 0 END) as exceededMonths,
            AVG(b.spentAmount / b.amount.value * 100) as averageUtilization
        )
        FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.isActive = true
        GROUP BY b.category.id, b.category.name
        HAVING SUM(CASE WHEN b.isExceeded = true THEN 1 ELSE 0 END) >= :minExceededMonths
        ORDER BY SUM(CASE WHEN b.isExceeded = true THEN 1 ELSE 0 END) DESC
    """)
    fun findCategoriesConsistentlyOverBudget(
        @Param("userId") userId: Long,
        @Param("minExceededMonths") minExceededMonths: Long
    ): List<Map<String, Any>>
    
    /**
     * Gets best performing budgets (low utilization, high adherence).
     */
    @Query("""
        SELECT b FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.month = :month 
        AND b.year = :year
        AND b.isActive = true
        AND b.spentAmount <= b.amount.value
        ORDER BY (b.spentAmount / b.amount.value)
    """)
    fun findBestPerformingBudgets(
        @Param("userId") userId: Long,
        @Param("month") month: Int,
        @Param("year") year: Int
    ): List<Budget>
    
    /**
     * Checks if budget exists for user, category, and period.
     */
    fun existsByUserIdAndCategoryIdAndMonthAndYear(
        userId: Long,
        categoryId: Long,
        month: Int,
        year: Int
    ): Boolean
    
    /**
     * Finds budgets requiring attention (exceeded or warning).
     */
    @Query("""
        SELECT b FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.isActive = true
        AND b.alertsEnabled = true
        AND (b.isExceeded = true OR b.isWarning = true)
        ORDER BY b.isExceeded DESC, (b.spentAmount / b.amount.value) DESC
    """)
    fun findBudgetsRequiringAttention(
        @Param("userId") userId: Long
    ): List<Budget>
    
    /**
     * Gets average budget amount by category across all periods.
     */
    @Query("""
        SELECT new map(
            b.category.id as categoryId,
            b.category.name as categoryName,
            AVG(b.amount.value) as averageBudget,
            AVG(b.spentAmount) as averageSpent,
            COUNT(b) as periodCount
        )
        FROM Budget b 
        WHERE b.user.id = :userId 
        AND b.isActive = true
        GROUP BY b.category.id, b.category.name
        ORDER BY AVG(b.amount.value) DESC
    """)
    fun getAverageBudgetByCategory(
        @Param("userId") userId: Long
    ): List<Map<String, Any>>
}