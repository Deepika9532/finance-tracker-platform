package com.example.port.out.persistence

import com.example.domain.Transaction
import com.example.domain.TransactionType
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Output port for Transaction persistence operations
 * This interface defines the contract for transaction data persistence
 * Implementation will be in the infrastructure layer
 */
interface TransactionRepositoryPort {
    
    // Create/Update operations
    fun save(transaction: Transaction): Transaction
    fun saveAll(transactions: List<Transaction>): List<Transaction>
    fun update(transaction: Transaction): Transaction
    fun delete(transactionId: Long)
    fun deleteAll(transactionIds: List<Long>)
    
    // Find operations
    fun findById(transactionId: Long): Transaction?
    fun findByUserId(userId: Long, limit: Int = 100, offset: Int = 0): List<Transaction>
    fun findByIds(transactionIds: List<Long>): List<Transaction>
    
    // Filter by type
    fun findByUserIdAndType(
        userId: Long,
        type: TransactionType,
        limit: Int = 100,
        offset: Int = 0
    ): List<Transaction>
    
    // Filter by category
    fun findByUserIdAndCategoryId(
        userId: Long,
        categoryId: Long,
        limit: Int = 100,
        offset: Int = 0
    ): List<Transaction>
    
    // Filter by date
    fun findByUserIdAndTransactionDateBetween(
        userId: Long,
        startDate: LocalDateTime,
        endDate: LocalDateTime,
        limit: Int = 100,
        offset: Int = 0
    ): List<Transaction>
    
    fun findByUserIdAndTransactionDateAfter(
        userId: Long,
        date: LocalDateTime,
        limit: Int = 100,
        offset: Int = 0
    ): List<Transaction>
    
    // Combined filters
    fun findByUserIdAndTypeAndTransactionDateBetween(
        userId: Long,
        type: TransactionType,
        startDate: LocalDateTime,
        endDate: LocalDateTime,
        limit: Int = 100,
        offset: Int = 0
    ): List<Transaction>
    
    fun findByUserIdAndCategoryIdAndTransactionDateBetween(
        userId: Long,
        categoryId: Long,
        startDate: LocalDateTime,
        endDate: LocalDateTime,
        limit: Int = 100,
        offset: Int = 0
    ): List<Transaction>
    
    fun findByUserIdAndTypeAndCategoryIdAndTransactionDateBetween(
        userId: Long,
        type: TransactionType,
        categoryId: Long,
        startDate: LocalDateTime,
        endDate: LocalDateTime,
        limit: Int = 100,
        offset: Int = 0
    ): List<Transaction>
    
    // Search operations
    fun searchByUserIdAndDescription(
        userId: Long,
        query: String,
        limit: Int = 50,
        offset: Int = 0
    ): List<Transaction>
    
    fun searchByUserIdAndMerchant(
        userId: Long,
        merchant: String,
        limit: Int = 50,
        offset: Int = 0
    ): List<Transaction>
    
    fun findByUserIdAndTags(
        userId: Long,
        tags: List<String>,
        limit: Int = 100,
        offset: Int = 0
    ): List<Transaction>
    
    // Recurring transactions
    fun findByUserIdAndIsRecurring(
        userId: Long,
        isRecurring: Boolean,
        limit: Int = 100,
        offset: Int = 0
    ): List<Transaction>
    
    // Count operations
    fun countByUserId(userId: Long): Int
    fun countByUserIdAndType(userId: Long, type: TransactionType): Int
    fun countByUserIdAndCategoryId(userId: Long, categoryId: Long): Int
    fun countByCategory(categoryName: String): Int
    fun countByCategoryAndUserId(categoryName: String, userId: Long): Int
    
    // Aggregation operations
    fun sumAmountByUserIdAndType(userId: Long, type: TransactionType): BigDecimal
    fun sumAmountByUserIdAndCategoryId(userId: Long, categoryId: Long): BigDecimal
    fun sumAmountByUserIdAndDateRange(
        userId: Long,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): BigDecimal
    
    fun sumAmountByUserIdAndTypeAndDateRange(
        userId: Long,
        type: TransactionType,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): BigDecimal
    
    // Statistics
    fun getTransactionStatsByUserId(userId: Long): TransactionStatsProjection
    fun getMonthlyTransactionSummary(
        userId: Long,
        year: Int,
        month: Int
    ): MonthlyTransactionSummary
    
    fun getCategoryBreakdown(
        userId: Long,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): List<CategoryTransactionSummary>
    
    fun getTopMerchants(userId: Long, limit: Int = 10): List<MerchantSummary>
    fun getSpendingTrend(userId: Long, days: Int = 30): List<DailySpending>
    
    // Batch operations
    fun updateCategory(transactionIds: List<Long>, newCategoryId: Long): Int
    fun updateCategoryForPredictions(
        oldCategory: String,
        newCategory: String,
        userId: Long
    ): Int
    fun deleteByCategoryId(categoryId: Long)
    
    // Complex queries
    fun findLargeTransactions(
        userId: Long,
        threshold: BigDecimal,
        limit: Int = 50
    ): List<Transaction>
    
    fun findDuplicateTransactions(
        userId: Long,
        withinHours: Int = 24
    ): List<List<Transaction>>
    
    fun findTransactionsWithoutCategory(userId: Long): List<Transaction>
}

data class TransactionStatsProjection(
    val totalTransactions: Int,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netAmount: BigDecimal,
    val averageTransactionAmount: BigDecimal
)

data class MonthlyTransactionSummary(
    val year: Int,
    val month: Int,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netAmount: BigDecimal,
    val transactionCount: Int
)

data class CategoryTransactionSummary(
    val categoryId: Long?,
    val categoryName: String?,
    val totalAmount: BigDecimal,
    val transactionCount: Int,
    val percentage: Double
)

data class MerchantSummary(
    val merchant: String,
    val totalAmount: BigDecimal,
    val transactionCount: Int
)

data class DailySpending(
    val date: LocalDateTime,
    val income: BigDecimal,
    val expense: BigDecimal,
    val net: BigDecimal
)