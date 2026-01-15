// src/main/kotlin/com/finance/tracker/infrastructure/cache/AnalyticsCache.kt
package com.finance.tracker.infrastructure.cache

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.Cacheable
import org.springframework.cache.annotation.Caching
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * Cache service for analytics data
 */
@Component
class AnalyticsCache(
    private val redisTemplate: RedisTemplate<String, Any>,
    private val cacheKeyGenerator: CacheKeyGenerator
) {
    
    /**
     * Cache spending summary
     */
    @Cacheable(
        value = ["analytics:summary"],
        key = "#userId + ':' + #startDate + ':' + #endDate",
        unless = "#result == null"
    )
    suspend fun getSpendingSummary(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): SpendingSummary? = withContext(Dispatchers.IO) {
        // This will be populated by @Cacheable
        null
    }
    
    /**
     * Store spending summary in cache
     */
    suspend fun putSpendingSummary(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        summary: SpendingSummary
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.analyticsKey(
            userId,
            "summary",
            mapOf("startDate" to startDate, "endDate" to endDate)
        )
        redisTemplate.opsForValue().set(key, summary, 2, TimeUnit.HOURS)
    }
    
    /**
     * Cache category breakdown
     */
    @Cacheable(
        value = ["analytics"],
        key = "'category-breakdown:' + #userId + ':' + #startDate + ':' + #endDate",
        unless = "#result == null || #result.isEmpty()"
    )
    suspend fun getCategoryBreakdown(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): Map<String, BigDecimal>? = withContext(Dispatchers.IO) {
        null
    }
    
    /**
     * Store category breakdown in cache
     */
    suspend fun putCategoryBreakdown(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        breakdown: Map<String, BigDecimal>
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.analyticsKey(
            userId,
            "category-breakdown",
            mapOf("startDate" to startDate, "endDate" to endDate)
        )
        redisTemplate.opsForValue().set(key, breakdown, 2, TimeUnit.HOURS)
    }
    
    /**
     * Cache monthly trends
     */
    @Cacheable(
        value = ["analytics:trends"],
        key = "'monthly-trends:' + #userId + ':' + #monthsBack",
        unless = "#result == null || #result.isEmpty()"
    )
    suspend fun getMonthlyTrends(
        userId: UUID,
        monthsBack: Int
    ): Map<String, BigDecimal>? = withContext(Dispatchers.IO) {
        null
    }
    
    /**
     * Store monthly trends in cache
     */
    suspend fun putMonthlyTrends(
        userId: UUID,
        monthsBack: Int,
        trends: Map<String, BigDecimal>
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.analyticsKey(
            userId,
            "monthly-trends",
            mapOf("monthsBack" to monthsBack)
        )
        redisTemplate.opsForValue().set(key, trends, 1, TimeUnit.HOURS)
    }
    
    /**
     * Cache spending patterns
     */
    suspend fun getSpendingPatterns(userId: UUID): SpendingPatterns? = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.analyticsKey(userId, "spending-patterns")
        redisTemplate.opsForValue().get(key) as? SpendingPatterns
    }
    
    /**
     * Store spending patterns in cache
     */
    suspend fun putSpendingPatterns(
        userId: UUID,
        patterns: SpendingPatterns
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.analyticsKey(userId, "spending-patterns")
        redisTemplate.opsForValue().set(key, patterns, 2, TimeUnit.HOURS)
    }
    
    /**
     * Cache income vs expense comparison
     */
    suspend fun getIncomeVsExpense(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): IncomeVsExpense? = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.analyticsKey(
            userId,
            "income-vs-expense",
            mapOf("startDate" to startDate, "endDate" to endDate)
        )
        redisTemplate.opsForValue().get(key) as? IncomeVsExpense
    }
    
    /**
     * Store income vs expense comparison
     */
    suspend fun putIncomeVsExpense(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        data: IncomeVsExpense
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.analyticsKey(
            userId,
            "income-vs-expense",
            mapOf("startDate" to startDate, "endDate" to endDate)
        )
        redisTemplate.opsForValue().set(key, data, 1, TimeUnit.HOURS)
    }
    
    /**
     * Cache savings rate
     */
    suspend fun getSavingsRate(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): SavingsRate? = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.analyticsKey(
            userId,
            "savings-rate",
            mapOf("startDate" to startDate, "endDate" to endDate)
        )
        redisTemplate.opsForValue().get(key) as? SavingsRate
    }
    
    /**
     * Store savings rate
     */
    suspend fun putSavingsRate(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        rate: SavingsRate
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.analyticsKey(
            userId,
            "savings-rate",
            mapOf("startDate" to startDate, "endDate" to endDate)
        )
        redisTemplate.opsForValue().set(key, rate, 2, TimeUnit.HOURS)
    }
    
    /**
     * Clear all analytics cache for a user
     */
    @CacheEvict(
        value = ["analytics", "analytics:summary", "analytics:trends"],
        allEntries = true
    )
    suspend fun clearUserAnalytics(userId: UUID) = withContext(Dispatchers.IO) {
        val pattern = cacheKeyGenerator.analyticsPattern(userId)
        val keys = redisTemplate.keys(pattern)
        if (keys.isNotEmpty()) {
            redisTemplate.delete(keys)
        }
    }
    
    /**
     * Clear specific analytics cache
     */
    suspend fun clearSpecificAnalytics(
        userId: UUID,
        analysisType: String
    ) = withContext(Dispatchers.IO) {
        val pattern = cacheKeyGenerator.analyticsKey(userId, analysisType) + "*"
        val keys = redisTemplate.keys(pattern)
        if (keys.isNotEmpty()) {
            redisTemplate.delete(keys)
        }
    }
    
    /**
     * Get cached dashboard data
     */
    suspend fun getDashboardData(userId: UUID): DashboardData? = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.analyticsKey(userId, "dashboard")
        redisTemplate.opsForValue().get(key) as? DashboardData
    }
    
    /**
     * Store dashboard data
     */
    suspend fun putDashboardData(
        userId: UUID,
        data: DashboardData
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.analyticsKey(userId, "dashboard")
        redisTemplate.opsForValue().set(key, data, 15, TimeUnit.MINUTES)
    }
}

/**
 * Spending summary data class
 */
data class SpendingSummary(
    val totalIncome: BigDecimal,
    val totalExpenses: BigDecimal,
    val netSavings: BigDecimal,
    val transactionCount: Int,
    val averageTransaction: BigDecimal,
    val largestExpense: BigDecimal,
    val startDate: LocalDate,
    val endDate: LocalDate
)

/**
 * Spending patterns data class
 */
data class SpendingPatterns(
    val mostFrequentDay: String,
    val mostFrequentCategory: String,
    val averageDailySpending: BigDecimal,
    val recurringExpenseRatio: Double,
    val peakSpendingHour: Int? = null
)

/**
 * Income vs expense data class
 */
data class IncomeVsExpense(
    val totalIncome: BigDecimal,
    val totalExpenses: BigDecimal,
    val difference: BigDecimal,
    val incomePercentage: Double,
    val expensePercentage: Double
)

/**
 * Savings rate data class
 */
data class SavingsRate(
    val savingsAmount: BigDecimal,
    val savingsRate: Double,
    val monthlyAverage: BigDecimal,
    val trend: String // "increasing", "decreasing", "stable"
)

/**
 * Dashboard data class
 */
data class DashboardData(
    val currentBalance: BigDecimal,
    val monthlyIncome: BigDecimal,
    val monthlyExpenses: BigDecimal,
    val monthlyBudget: BigDecimal,
    val budgetUtilization: Double,
    val topCategories: Map<String, BigDecimal>,
    val recentTransactions: Int,
    val upcomingBills: Int,
    val savingsGoalProgress: Double,
    val lastUpdated: java.time.Instant
)