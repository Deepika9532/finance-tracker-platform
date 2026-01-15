// src/main/kotlin/com/finance/tracker/infrastructure/cache/BudgetCache.kt
package com.finance.tracker.infrastructure.cache

import com.finance.tracker.domain.entities.Budget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.CachePut
import org.springframework.cache.annotation.Cacheable
import org.springframework.cache.annotation.Caching
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * Cache service for budget data
 */
@Component
class BudgetCache(
    private val redisTemplate: RedisTemplate<String, Any>,
    private val cacheKeyGenerator: CacheKeyGenerator
) {
    
    /**
     * Cache a single budget
     */
    @Cacheable(
        value = ["budgets"],
        key = "#userId + ':' + #budgetId",
        unless = "#result == null"
    )
    suspend fun getBudget(
        userId: UUID,
        budgetId: UUID
    ): Budget? = withContext(Dispatchers.IO) {
        null
    }
    
    /**
     * Store budget in cache
     */
    @CachePut(
        value = ["budgets"],
        key = "#budget.userId + ':' + #budget.id"
    )
    suspend fun putBudget(budget: Budget): Budget = withContext(Dispatchers.IO) {
        budget
    }
    
    /**
     * Cache list of budgets
     */
    @Cacheable(
        value = ["budgets"],
        key = "'list:' + #userId",
        unless = "#result == null || #result.isEmpty()"
    )
    suspend fun getBudgetList(userId: UUID): List<Budget>? = withContext(Dispatchers.IO) {
        null
    }
    
    /**
     * Store budget list in cache
     */
    suspend fun putBudgetList(
        userId: UUID,
        budgets: List<Budget>
    ) = withContext(Dispatchers.IO) {
        val key = "budgets:list:${userId}"
        redisTemplate.opsForValue().set(key, budgets, 1, TimeUnit.HOURS)
    }
    
    /**
     * Cache active budgets
     */
    suspend fun getActiveBudgets(userId: UUID): List<Budget>? = withContext(Dispatchers.IO) {
        val key = "budgets:active:${userId}"
        @Suppress("UNCHECKED_CAST")
        redisTemplate.opsForValue().get(key) as? List<Budget>
    }
    
    /**
     * Store active budgets
     */
    suspend fun putActiveBudgets(
        userId: UUID,
        budgets: List<Budget>
    ) = withContext(Dispatchers.IO) {
        val key = "budgets:active:${userId}"
        redisTemplate.opsForValue().set(key, budgets, 1, TimeUnit.HOURS)
    }
    
    /**
     * Cache budgets by category
     */
    suspend fun getBudgetsByCategory(
        userId: UUID,
        categoryId: UUID
    ): List<Budget>? = withContext(Dispatchers.IO) {
        val key = "budgets:category:${userId}:${categoryId}"
        @Suppress("UNCHECKED_CAST")
        redisTemplate.opsForValue().get(key) as? List<Budget>
    }
    
    /**
     * Store budgets by category
     */
    suspend fun putBudgetsByCategory(
        userId: UUID,
        categoryId: UUID,
        budgets: List<Budget>
    ) = withContext(Dispatchers.IO) {
        val key = "budgets:category:${userId}:${categoryId}"
        redisTemplate.opsForValue().set(key, budgets, 1, TimeUnit.HOURS)
    }
    
    /**
     * Cache current budgets
     */
    suspend fun getCurrentBudgets(
        userId: UUID,
        currentDate: LocalDate
    ): List<Budget>? = withContext(Dispatchers.IO) {
        val key = "budgets:current:${userId}:${currentDate}"
        @Suppress("UNCHECKED_CAST")
        redisTemplate.opsForValue().get(key) as? List<Budget>
    }
    
    /**
     * Store current budgets
     */
    suspend fun putCurrentBudgets(
        userId: UUID,
        currentDate: LocalDate,
        budgets: List<Budget>
    ) = withContext(Dispatchers.IO) {
        val key = "budgets:current:${userId}:${currentDate}"
        redisTemplate.opsForValue().set(key, budgets, 1, TimeUnit.HOURS)
    }
    
    /**
     * Cache budget utilization
     */
    @Cacheable(
        value = ["budgets:utilization"],
        key = "#userId + ':' + #budgetId",
        unless = "#result == null"
    )
    suspend fun getBudgetUtilization(
        userId: UUID,
        budgetId: UUID
    ): BudgetUtilization? = withContext(Dispatchers.IO) {
        null
    }
    
    /**
     * Store budget utilization
     */
    suspend fun putBudgetUtilization(
        userId: UUID,
        budgetId: UUID,
        utilization: BudgetUtilization
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.budgetUtilizationKey(userId, budgetId)
        redisTemplate.opsForValue().set(key, utilization, 15, TimeUnit.MINUTES)
    }
    
    /**
     * Cache budget summary
     */
    @Cacheable(
        value = ["budgets:summary"],
        key = "'summary:' + #userId + ':' + #startDate + ':' + #endDate",
        unless = "#result == null"
    )
    suspend fun getBudgetSummary(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): BudgetSummary? = withContext(Dispatchers.IO) {
        null
    }
    
    /**
     * Store budget summary
     */
    suspend fun putBudgetSummary(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        summary: BudgetSummary
    ) = withContext(Dispatchers.IO) {
        val key = "budgets:summary:${userId}:${startDate}:${endDate}"
        redisTemplate.opsForValue().set(key, summary, 30, TimeUnit.MINUTES)
    }
    
    /**
     * Cache overspent budgets
     */
    suspend fun getOverspentBudgets(userId: UUID): List<Budget>? = withContext(Dispatchers.IO) {
        val key = "budgets:overspent:${userId}"
        @Suppress("UNCHECKED_CAST")
        redisTemplate.opsForValue().get(key) as? List<Budget>
    }
    
    /**
     * Store overspent budgets
     */
    suspend fun putOverspentBudgets(
        userId: UUID,
        budgets: List<Budget>
    ) = withContext(Dispatchers.IO) {
        val key = "budgets:overspent:${userId}"
        redisTemplate.opsForValue().set(key, budgets, 10, TimeUnit.MINUTES)
    }
    
    /**
     * Cache budgets nearing limit
     */
    suspend fun getBudgetsNearingLimit(
        userId: UUID,
        threshold: Double
    ): List<Budget>? = withContext(Dispatchers.IO) {
        val key = "budgets:nearing-limit:${userId}:${threshold}"
        @Suppress("UNCHECKED_CAST")
        redisTemplate.opsForValue().get(key) as? List<Budget>
    }
    
    /**
     * Store budgets nearing limit
     */
    suspend fun putBudgetsNearingLimit(
        userId: UUID,
        threshold: Double,
        budgets: List<Budget>
    ) = withContext(Dispatchers.IO) {
        val key = "budgets:nearing-limit:${userId}:${threshold}"
        redisTemplate.opsForValue().set(key, budgets, 15, TimeUnit.MINUTES)
    }
    
    /**
     * Cache total budget amount
     */
    suspend fun getTotalBudgetAmount(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal? = withContext(Dispatchers.IO) {
        val key = "budgets:total:${userId}:${startDate}:${endDate}"
        redisTemplate.opsForValue().get(key) as? BigDecimal
    }
    
    /**
     * Store total budget amount
     */
    suspend fun putTotalBudgetAmount(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        total: BigDecimal
    ) = withContext(Dispatchers.IO) {
        val key = "budgets:total:${userId}:${startDate}:${endDate}"
        redisTemplate.opsForValue().set(key, total, 1, TimeUnit.HOURS)
    }
    
    /**
     * Cache total spent amount
     */
    suspend fun getTotalSpentAmount(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal? = withContext(Dispatchers.IO) {
        val key = "budgets:spent:${userId}:${startDate}:${endDate}"
        redisTemplate.opsForValue().get(key) as? BigDecimal
    }
    
    /**
     * Store total spent amount
     */
    suspend fun putTotalSpentAmount(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        total: BigDecimal
    ) = withContext(Dispatchers.IO) {
        val key = "budgets:spent:${userId}:${startDate}:${endDate}"
        redisTemplate.opsForValue().set(key, total, 15, TimeUnit.MINUTES)
    }
    
    /**
     * Cache average utilization
     */
    suspend fun getAverageBudgetUtilization(
        userId: UUID,
        monthsBack: Int
    ): Double? = withContext(Dispatchers.IO) {
        val key = "budgets:avg-utilization:${userId}:${monthsBack}"
        (redisTemplate.opsForValue().get(key) as? Number)?.toDouble()
    }
    
    /**
     * Store average utilization
     */
    suspend fun putAverageBudgetUtilization(
        userId: UUID,
        monthsBack: Int,
        average: Double
    ) = withContext(Dispatchers.IO) {
        val key = "budgets:avg-utilization:${userId}:${monthsBack}"
        redisTemplate.opsForValue().set(key, average, 1, TimeUnit.HOURS)
    }
    
    /**
     * Cache budget performance metrics
     */
    suspend fun getBudgetPerformance(userId: UUID): BudgetPerformance? = withContext(Dispatchers.IO) {
        val key = "budgets:performance:${userId}"
        redisTemplate.opsForValue().get(key) as? BudgetPerformance
    }
    
    /**
     * Store budget performance metrics
     */
    suspend fun putBudgetPerformance(
        userId: UUID,
        performance: BudgetPerformance
    ) = withContext(Dispatchers.IO) {
        val key = "budgets:performance:${userId}"
        redisTemplate.opsForValue().set(key, performance, 30, TimeUnit.MINUTES)
    }
    
    /**
     * Evict budget from cache
     */
    @Caching(
        evict = [
            CacheEvict(value = ["budgets"], key = "#userId + ':' + #budgetId"),
            CacheEvict(value = ["budgets:utilization"], key = "#userId + ':' + #budgetId"),
            CacheEvict(value = ["budgets:summary"], allEntries = true)
        ]
    )
    suspend fun evictBudget(userId: UUID, budgetId: UUID) = withContext(Dispatchers.IO) {
        // Additional cleanup
        clearBudgetLists(userId)
    }
    
    /**
     * Clear all budget caches for a user
     */
    @Caching(
        evict = [
            CacheEvict(value = ["budgets"], allEntries = true),
            CacheEvict(value = ["budgets:utilization"], allEntries = true),
            CacheEvict(value = ["budgets:summary"], allEntries = true)
        ]
    )
    suspend fun clearUserBudgets(userId: UUID) = withContext(Dispatchers.IO) {
        val pattern = cacheKeyGenerator.budgetPattern(userId)
        val keys = redisTemplate.keys(pattern)
        if (keys.isNotEmpty()) {
            redisTemplate.delete(keys)
        }
    }
    
    /**
     * Clear budget list caches
     */
    suspend fun clearBudgetLists(userId: UUID) = withContext(Dispatchers.IO) {
        val patterns = listOf(
            "budgets:list:${userId}",
            "budgets:active:${userId}",
            "budgets:current:${userId}:*",
            "budgets:overspent:${userId}",
            "budgets:nearing-limit:${userId}:*"
        )
        
        patterns.forEach { pattern ->
            val keys = redisTemplate.keys(pattern)
            if (keys.isNotEmpty()) {
                redisTemplate.delete(keys)
            }
        }
    }
    
    /**
     * Invalidate caches after budget update
     */
    suspend fun invalidateAfterUpdate(userId: UUID, budgetId: UUID) = withContext(Dispatchers.IO) {
        // Clear utilization cache
        val utilizationKey = cacheKeyGenerator.budgetUtilizationKey(userId, budgetId)
        redisTemplate.delete(utilizationKey)
        
        // Clear list caches
        clearBudgetLists(userId)
        
        // Clear summary caches
        val summaryPattern = "budgets:summary:${userId}:*"
        val summaryKeys = redisTemplate.keys(summaryPattern)
        if (summaryKeys.isNotEmpty()) {
            redisTemplate.delete(summaryKeys)
        }
    }
}

/**
 * Budget utilization data class
 */
data class BudgetUtilization(
    val budgetId: UUID,
    val budgetAmount: BigDecimal,
    val spentAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val utilizationPercentage: Double,
    val isOverspent: Boolean,
    val daysRemaining: Int,
    val projectedSpending: BigDecimal? = null,
    val lastUpdated: java.time.Instant
)

/**
 * Budget summary data class
 */
data class BudgetSummary(
    val totalBudgetAmount: BigDecimal,
    val totalSpentAmount: BigDecimal,
    val totalRemainingAmount: BigDecimal,
    val overallUtilizationPercentage: Double,
    val budgetCount: Int,
    val overBudgetCount: Int,
    val nearLimitCount: Int,
    val categoryBreakdown: Map<String, BudgetCategoryInfo>,
    val startDate: LocalDate,
    val endDate: LocalDate
)

/**
 * Budget category info
 */
data class BudgetCategoryInfo(
    val categoryName: String,
    val budgetAmount: BigDecimal,
    val spentAmount: BigDecimal,
    val utilizationPercentage: Double
)

/**
 * Budget performance metrics
 */
data class BudgetPerformance(
    val averageUtilization: Double,
    val budgetAdherenceRate: Double, // % of budgets not overspent
    val totalSavings: BigDecimal,
    val monthlyTrend: String, // "improving", "declining", "stable"
    val mostControlledCategory: String,
    val leastControlledCategory: String,
    val lastCalculated: java.time.Instant
)