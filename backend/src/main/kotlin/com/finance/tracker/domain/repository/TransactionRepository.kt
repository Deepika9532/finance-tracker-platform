package com.finance.tracker.domain.repository

import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.entities.TransactionType
import com.finance.tracker.domain.entities.RecurrencePattern
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * Repository interface for Transaction entity.
 * Provides data access operations for transaction management.
 */
@Repository
interface TransactionRepository : JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {
    
    // ========== Basic Queries ==========
    
    /**
     * Finds all transactions for a user.
     */
    fun findAllByUserId(userId: Long): List<Transaction>
    
    /**
     * Finds all transactions for a user with pagination.
     */
    fun findAllByUserId(userId: Long, pageable: Pageable): Page<Transaction>
    
    /**
     * Finds transactions by user and type.
     */
    fun findAllByUserIdAndTransactionType(
        userId: Long,
        transactionType: TransactionType
    ): List<Transaction>
    
    /**
     * Finds transactions by user and category.
     */
    fun findAllByUserIdAndCategoryId(userId: Long, categoryId: Long): List<Transaction>
    
    /**
     * Finds transactions by user and account.
     */
    fun findAllByUserIdAndAccountId(userId: Long, accountId: Long): List<Transaction>
    
    // ========== Date Range Queries ==========
    
    /**
     * Finds transactions within a date range.
     */
    fun findAllByUserIdAndDateBetween(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<Transaction>
    
    /**
     * Finds transactions within a date range with pagination.
     */
    fun findAllByUserIdAndDateBetween(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate,
        pageable: Pageable
    ): Page<Transaction>
    
    /**
     * Finds transactions for a specific date.
     */
    fun findAllByUserIdAndDate(userId: Long, date: LocalDate): List<Transaction>
    
    /**
     * Finds transactions after a specific date.
     */
    fun findAllByUserIdAndDateGreaterThanEqual(userId: Long, date: LocalDate): List<Transaction>
    
    /**
     * Finds transactions before a specific date.
     */
    fun findAllByUserIdAndDateLessThanEqual(userId: Long, date: LocalDate): List<Transaction>
    
    // ========== Amount Queries ==========
    
    /**
     * Finds transactions above a certain amount.
     */
    fun findAllByUserIdAndAmountGreaterThan(userId: Long, amount: Double): List<Transaction>
    
    /**
     * Finds transactions below a certain amount.
     */
    fun findAllByUserIdAndAmountLessThan(userId: Long, amount: Double): List<Transaction>
    
    /**
     * Finds transactions within an amount range.
     */
    fun findAllByUserIdAndAmountBetween(
        userId: Long,
        minAmount: Double,
        maxAmount: Double
    ): List<Transaction>
    
    // ========== Status & Flags ==========
    
    /**
     * Finds pending transactions.
     */
    fun findAllByUserIdAndIsPendingTrue(userId: Long): List<Transaction>
    
    /**
     * Finds flagged transactions.
     */
    fun findAllByUserIdAndIsFlaggedTrue(userId: Long): List<Transaction>
    
    /**
     * Finds unverified transactions.
     */
    fun findAllByUserIdAndIsVerifiedFalse(userId: Long): List<Transaction>
    
    /**
     * Finds recurring transactions.
     */
    fun findAllByUserIdAndIsRecurringTrue(userId: Long): List<Transaction>
    
    /**
     * Finds recurring transactions by pattern.
     */
    fun findAllByUserIdAndIsRecurringTrueAndRecurrencePattern(
        userId: Long,
        pattern: RecurrencePattern
    ): List<Transaction>
    
    // ========== Tag Queries ==========
    
    /**
     * Finds transactions with a specific tag.
     */
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND :tag MEMBER OF t.tags")
    fun findAllByUserIdAndTag(
        @Param("userId") userId: Long,
        @Param("tag") tag: String
    ): List<Transaction>
    
    /**
     * Finds distinct tags used by a user.
     */
    @Query("SELECT DISTINCT tag FROM Transaction t JOIN t.tags tag WHERE t.user.id = :userId")
    fun findDistinctTagsByUserId(@Param("userId") userId: Long): List<String>
    
    // ========== Search ==========
    
    /**
     * Searches transactions by description.
     */
    fun findAllByUserIdAndDescriptionContainingIgnoreCase(
        userId: Long,
        description: String
    ): List<Transaction>
    
    /**
     * Searches transactions by reference.
     */
    fun findAllByUserIdAndReferenceContainingIgnoreCase(
        userId: Long,
        reference: String
    ): List<Transaction>
    
    /**
     * Full-text search across multiple fields.
     */
    @Query("""
        SELECT t FROM Transaction t 
        WHERE t.user.id = :userId 
        AND (
            LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(t.notes) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(t.reference) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(t.location) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        )
    """)
    fun searchTransactions(
        @Param("userId") userId: Long,
        @Param("searchTerm") searchTerm: String
    ): List<Transaction>
    
    // ========== Aggregation Queries ==========
    
    /**
     * Calculates total income for a user within a date range.
     */
    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) 
        FROM Transaction t 
        WHERE t.user.id = :userId 
        AND t.transactionType = 'INCOME'
        AND t.date BETWEEN :startDate AND :endDate
    """)
    fun calculateTotalIncome(
        @Param("userId") userId: Long,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): Double
    
    /**
     * Calculates total expenses for a user within a date range.
     */
    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) 
        FROM Transaction t 
        WHERE t.user.id = :userId 
        AND t.transactionType = 'EXPENSE'
        AND t.date BETWEEN :startDate AND :endDate
    """)
    fun calculateTotalExpenses(
        @Param("userId") userId: Long,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): Double
    
    /**
     * Calculates net income (income - expenses) for a date range.
     */
    @Query("""
        SELECT COALESCE(
            SUM(CASE WHEN t.transactionType = 'INCOME' THEN t.amount ELSE -t.amount END), 0
        )
        FROM Transaction t 
        WHERE t.user.id = :userId 
        AND t.transactionType IN ('INCOME', 'EXPENSE')
        AND t.date BETWEEN :startDate AND :endDate
    """)
    fun calculateNetIncome(
        @Param("userId") userId: Long,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): Double
    
    /**
     * Calculates spending by category.
     */
    @Query("""
        SELECT new map(
            t.category.id as categoryId,
            t.category.name as categoryName,
            SUM(t.amount) as totalAmount,
            COUNT(t) as transactionCount
        )
        FROM Transaction t 
        WHERE t.user.id = :userId 
        AND t.transactionType = 'EXPENSE'
        AND t.date BETWEEN :startDate AND :endDate
        GROUP BY t.category.id, t.category.name
        ORDER BY SUM(t.amount) DESC
    """)
    fun calculateSpendingByCategory(
        @Param("userId") userId: Long,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): List<Map<String, Any>>
    
    /**
     * Calculates income by category.
     */
    @Query("""
        SELECT new map(
            t.category.id as categoryId,
            t.category.name as categoryName,
            SUM(t.amount) as totalAmount,
            COUNT(t) as transactionCount
        )
        FROM Transaction t 
        WHERE t.user.id = :userId 
        AND t.transactionType = 'INCOME'
        AND t.date BETWEEN :startDate AND :endDate
        GROUP BY t.category.id, t.category.name
        ORDER BY SUM(t.amount) DESC
    """)
    fun calculateIncomeByCategory(
        @Param("userId") userId: Long,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): List<Map<String, Any>>
    
    /**
     * Gets monthly transaction summary.
     */
    @Query("""
        SELECT new map(
            FUNCTION('YEAR', t.date) as year,
            FUNCTION('MONTH', t.date) as month,
            t.transactionType as type,
            SUM(t.amount) as totalAmount,
            COUNT(t) as transactionCount,
            AVG(t.amount) as averageAmount
        )
        FROM Transaction t 
        WHERE t.user.id = :userId 
        AND t.date BETWEEN :startDate AND :endDate
        GROUP BY FUNCTION('YEAR', t.date), FUNCTION('MONTH', t.date), t.transactionType
        ORDER BY FUNCTION('YEAR', t.date), FUNCTION('MONTH', t.date)
    """)
    fun getMonthlyTransactionSummary(
        @Param("userId") userId: Long,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): List<Map<String, Any>>
    
    /**
     * Gets spending trend by day of week.
     */
    @Query("""
        SELECT new map(
            FUNCTION('DAYOFWEEK', t.date) as dayOfWeek,
            SUM(t.amount) as totalAmount,
            COUNT(t) as transactionCount,
            AVG(t.amount) as averageAmount
        )
        FROM Transaction t 
        WHERE t.user.id = :userId 
        AND t.transactionType = 'EXPENSE'
        AND t.date BETWEEN :startDate AND :endDate
        GROUP BY FUNCTION('DAYOFWEEK', t.date)
        ORDER BY FUNCTION('DAYOFWEEK', t.date)
    """)
    fun getSpendingTrendByDayOfWeek(
        @Param("userId") userId: Long,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): List<Map<String, Any>>
    
    // ========== Statistics ==========
    
    /**
     * Counts transactions by user.
     */
    fun countByUserId(userId: Long): Long
    
    /**
     * Counts transactions by user and type.
     */
    fun countByUserIdAndTransactionType(userId: Long, transactionType: TransactionType): Long
    
    /**
     * Counts transactions by user within date range.
     */
    fun countByUserIdAndDateBetween(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): Long
    
    /**
     * Gets average transaction amount by category.
     */
    @Query("""
        SELECT AVG(t.amount) 
        FROM Transaction t 
        WHERE t.user.id = :userId 
        AND t.category.id = :categoryId
        AND t.date BETWEEN :startDate AND :endDate
    """)
    fun getAverageTransactionAmountByCategory(
        @Param("userId") userId: Long,
        @Param("categoryId") categoryId: Long,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): Double?
    
    /**
     * Finds largest transactions.
     */
    @Query("""
        SELECT t FROM Transaction t 
        WHERE t.user.id = :userId 
        AND t.transactionType = :type
        AND t.date BETWEEN :startDate AND :endDate
        ORDER BY t.amount DESC
    """)
    fun findLargestTransactions(
        @Param("userId") userId: Long,
        @Param("type") type: TransactionType,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate,
        pageable: Pageable
    ): List<Transaction>
    
    /**
     * Finds recent transactions.
     */
    @Query("""
        SELECT t FROM Transaction t 
        WHERE t.user.id = :userId 
        ORDER BY t.date DESC, t.createdAt DESC
    """)
    fun findRecentTransactions(
        @Param("userId") userId: Long,
        pageable: Pageable
    ): List<Transaction>
    
    /**
     * Finds transactions with attachments.
     */
    fun findAllByUserIdAndHasAttachmentTrue(userId: Long): List<Transaction>
    
    /**
     * Finds duplicate transactions (same amount, date, and category within time window).
     */
    @Query("""
        SELECT t FROM Transaction t 
        WHERE t.user.id = :userId 
        AND t.amount = :amount 
        AND t.date = :date 
        AND t.category.id = :categoryId
        AND t.id != :excludeId
    """)
    fun findPotentialDuplicates(
        @Param("userId") userId: Long,
        @Param("amount") amount: Double,
        @Param("date") date: LocalDate,
        @Param("categoryId") categoryId: Long,
        @Param("excludeId") excludeId: Long
    ): List<Transaction>
    
    /**
     * Deletes old deleted transactions (hard delete soft-deleted records).
     */
    @Query("DELETE FROM Transaction t WHERE t.deletedAt < :thresholdDate")
    fun purgeOldDeletedTransactions(@Param("thresholdDate") thresholdDate: LocalDateTime)
}