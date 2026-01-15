// src/main/kotlin/com/finance/tracker/infrastructure/cache/TransactionCache.kt
package com.finance.tracker.infrastructure.cache

import com.finance.tracker.domain.entities.Transaction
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
 * Cache service for transaction data
 */
@Component
class TransactionCache(
    private val redisTemplate: RedisTemplate<String, Any>,
    private val cacheKeyGenerator: CacheKeyGenerator
) {
    
    /**
     * Cache a single transaction
     */
    @Cacheable(
        value = ["transactions"],
        key = "#userId + ':' + #transactionId",
        unless = "#result == null"
    )
    suspend fun getTransaction(
        userId: UUID,
        transactionId: UUID
    ): Transaction? = withContext(Dispatchers.IO) {
        null
    }
    
    /**
     * Store transaction in cache
     */
    @CachePut(
        value = ["transactions"],
        key = "#transaction.userId + ':' + #transaction.id"
    )
    suspend fun putTransaction(transaction: Transaction): Transaction = withContext(Dispatchers.IO) {
        transaction
    }
    
    /**
     * Cache list of transactions
     */
    @Cacheable(
        value = ["transactions:list"],
        key = "#userId + ':' + #startDate + ':' + #endDate + ':' + #type",
        unless = "#result == null || #result.isEmpty()"
    )
    suspend fun getTransactionList(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        type: String?
    ): List<Transaction>? = withContext(Dispatchers.IO) {
        null
    }
    
    /**
     * Store transaction list in cache
     */
    suspend fun putTransactionList(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        type: String?,
        transactions: List<Transaction>
    ) = withContext(Dispatchers.IO) {
        val params = mutableMapOf<String, Any>(
            "startDate" to startDate,
            "endDate" to endDate
        )
        if (type != null) params["type"] = type
        
        val key = cacheKeyGenerator.transactionListKey(userId, params)
        redisTemplate.opsForValue().set(key, transactions, 15, TimeUnit.MINUTES)
    }
    
    /**
     * Cache transactions by category
     */
    suspend fun getTransactionsByCategory(
        userId: UUID,
        categoryId: UUID
    ): List<Transaction>? = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.transactionListKey(
            userId,
            mapOf("categoryId" to categoryId)
        )
        @Suppress("UNCHECKED_CAST")
        redisTemplate.opsForValue().get(key) as? List<Transaction>
    }
    
    /**
     * Store transactions by category
     */
    suspend fun putTransactionsByCategory(
        userId: UUID,
        categoryId: UUID,
        transactions: List<Transaction>
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.transactionListKey(
            userId,
            mapOf("categoryId" to categoryId)
        )
        redisTemplate.opsForValue().set(key, transactions, 30, TimeUnit.MINUTES)
    }
    
    /**
     * Cache recent transactions
     */
    suspend fun getRecentTransactions(
        userId: UUID,
        limit: Int
    ): List<Transaction>? = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.transactionListKey(
            userId,
            mapOf("recent" to limit)
        )
        @Suppress("UNCHECKED_CAST")
        redisTemplate.opsForValue().get(key) as? List<Transaction>
    }
    
    /**
     * Store recent transactions
     */
    suspend fun putRecentTransactions(
        userId: UUID,
        limit: Int,
        transactions: List<Transaction>
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.transactionListKey(
            userId,
            mapOf("recent" to limit)
        )
        redisTemplate.opsForValue().set(key, transactions, 5, TimeUnit.MINUTES)
    }
    
    /**
     * Cache transaction summary
     */
    @Cacheable(
        value = ["transactions:summary"],
        key = "'summary:' + #userId + ':' + #startDate + ':' + #endDate",
        unless = "#result == null"
    )
    suspend fun getTransactionSummary(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): TransactionSummary? = withContext(Dispatchers.IO) {
        null
    }
    
    /**
     * Store transaction summary
     */
    suspend fun putTransactionSummary(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        summary: TransactionSummary
    ) = withContext(Dispatchers.IO) {
        val key = "transactions:summary:${userId}:${startDate}:${endDate}"
        redisTemplate.opsForValue().set(key, summary, 30, TimeUnit.MINUTES)
    }
    
    /**
     * Cache recurring transactions
     */
    suspend fun getRecurringTransactions(userId: UUID): List<Transaction>? = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.transactionListKey(
            userId,
            mapOf("recurring" to true)
        )
        @Suppress("UNCHECKED_CAST")
        redisTemplate.opsForValue().get(key) as? List<Transaction>
    }
    
    /**
     * Store recurring transactions
     */
    suspend fun putRecurringTransactions(
        userId: UUID,
        transactions: List<Transaction>
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.transactionListKey(
            userId,
            mapOf("recurring" to true)
        )
        redisTemplate.opsForValue().set(key, transactions, 1, TimeUnit.HOURS)
    }
    
    /**
     * Cache pending transactions
     */
    suspend fun getPendingTransactions(userId: UUID): List<Transaction>? = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.transactionListKey(
            userId,
            mapOf("status" to "pending")
        )
        @Suppress("UNCHECKED_CAST")
        redisTemplate.opsForValue().get(key) as? List<Transaction>
    }
    
    /**
     * Store pending transactions
     */
    suspend fun putPendingTransactions(
        userId: UUID,
        transactions: List<Transaction>
    ) = withContext(Dispatchers.IO) {
        val key = cacheKeyGenerator.transactionListKey(
            userId,
            mapOf("status" to "pending")
        )
        redisTemplate.opsForValue().set(key, transactions, 10, TimeUnit.MINUTES)
    }
    
    /**
     * Cache transaction count
     */
    suspend fun getTransactionCount(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): Int? = withContext(Dispatchers.IO) {
        val key = "transactions:count:${userId}:${startDate}:${endDate}"
        (redisTemplate.opsForValue().get(key) as? Number)?.toInt()
    }
    
    /**
     * Store transaction count
     */
    suspend fun putTransactionCount(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        count: Int
    ) = withContext(Dispatchers.IO) {
        val key = "transactions:count:${userId}:${startDate}:${endDate}"
        redisTemplate.opsForValue().set(key, count, 30, TimeUnit.MINUTES)
    }
    
    /**
     * Cache total amount by type
     */
    suspend fun getTotalByType(
        userId: UUID,
        type: Transaction.TransactionType,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal? = withContext(Dispatchers.IO) {
        val key = "transactions:total:${userId}:${type}:${startDate}:${endDate}"
        redisTemplate.opsForValue().get(key) as? BigDecimal
    }
    
    /**
     * Store total amount by type
     */
    suspend fun putTotalByType(
        userId: UUID,
        type: Transaction.TransactionType,
        startDate: LocalDate,
        endDate: LocalDate,
        total: BigDecimal
    ) = withContext(Dispatchers.IO) {
        val key = "transactions:total:${userId}:${type}:${startDate}:${endDate}"
        redisTemplate.opsForValue().set(key, total, 30, TimeUnit.MINUTES)
    }
    
    /**
     * Evict transaction from cache
     */
    @Caching(
        evict = [
            CacheEvict(value = ["transactions"], key = "#userId + ':' + #transactionId"),
            CacheEvict(value = ["transactions:list"], allEntries = true),
            CacheEvict(value = ["transactions:summary"], allEntries = true)
        ]
    )
    suspend fun evictTransaction(userId: UUID, transactionId: UUID) = withContext(Dispatchers.IO) {
        // Additional cleanup if needed
    }
    
    /**
     * Clear all transaction caches for a user
     */
    @Caching(
        evict = [
            CacheEvict(value = ["transactions"], allEntries = true),
            CacheEvict(value = ["transactions:list"], allEntries = true),
            CacheEvict(value = ["transactions:summary"], allEntries = true)
        ]
    )
    suspend fun clearUserTransactions(userId: UUID) = withContext(Dispatchers.IO) {
        val pattern = cacheKeyGenerator.transactionPattern(userId)
        val keys = redisTemplate.keys(pattern)
        if (keys.isNotEmpty()) {
            redisTemplate.delete(keys)
        }
    }
    
    /**
     * Clear all transaction list caches
     */
    suspend fun clearTransactionLists(userId: UUID) = withContext(Dispatchers.IO) {
        val pattern = "transactions:${userId}:*"
        val keys = redisTemplate.keys(pattern)
        if (keys.isNotEmpty()) {
            redisTemplate.delete(keys)
        }
    }
    
    /**
     * Invalidate caches after transaction update
     */
    suspend fun invalidateAfterUpdate(userId: UUID) = withContext(Dispatchers.IO) {
        // Clear list caches and summaries, but keep individual transactions
        clearTransactionLists(userId)
        
        // Clear related summary caches
        val summaryPattern = "transactions:summary:${userId}:*"
        val summaryKeys = redisTemplate.keys(summaryPattern)
        if (summaryKeys.isNotEmpty()) {
            redisTemplate.delete(summaryKeys)
        }
    }
}

/**
 * Transaction summary data class
 */
data class TransactionSummary(
    val totalIncome: BigDecimal,
    val totalExpenses: BigDecimal,
    val transactionCount: Int,
    val incomeTransactionCount: Int,
    val expenseTransactionCount: Int,
    val averageIncome: BigDecimal,
    val averageExpense: BigDecimal,
    val netAmount: BigDecimal,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val categoryBreakdown: Map<String, BigDecimal> = emptyMap()
)