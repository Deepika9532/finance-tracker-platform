package com.finance.tracker.domain.repository

import com.finance.tracker.domain.entities.Category
import com.finance.tracker.domain.entities.CategoryType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

/**
 * Repository interface for Category entity.
 * Provides data access operations for category management.
 */
@Repository
interface CategoryRepository : JpaRepository<Category, Long>, JpaSpecificationExecutor<Category> {
    
    // ========== Basic Queries ==========
    
    /**
     * Finds all categories for a user.
     */
    fun findAllByUserId(userId: Long): List<Category>
    
    /**
     * Finds all active categories for a user.
     */
    fun findAllByUserIdAndIsActiveTrue(userId: Long): List<Category>
    
    /**
     * Finds categories by name.
     */
    fun findByUserIdAndName(userId: Long, name: String): Optional<Category>
    
    /**
     * Finds categories by name (case-insensitive).
     */
    fun findByUserIdAndNameIgnoreCase(userId: Long, name: String): Optional<Category>
    
    /**
     * Checks if category name exists for user.
     */
    fun existsByUserIdAndName(userId: Long, name: String): Boolean
    
    /**
     * Checks if category name exists for user (case-insensitive).
     */
    fun existsByUserIdAndNameIgnoreCase(userId: Long, name: String): Boolean
    
    // ========== Type Queries ==========
    
    /**
     * Finds categories by type.
     */
    fun findAllByUserIdAndCategoryType(userId: Long, categoryType: CategoryType): List<Category>
    
    /**
     * Finds active categories by type.
     */
    fun findAllByUserIdAndCategoryTypeAndIsActiveTrue(
        userId: Long,
        categoryType: CategoryType
    ): List<Category>
    
    /**
     * Finds income categories.
     */
    @Query("SELECT c FROM Category c WHERE c.user.id = :userId AND c.categoryType = 'INCOME' AND c.isActive = true")
    fun findIncomeCategories(@Param("userId") userId: Long): List<Category>
    
    /**
     * Finds expense categories.
     */
    @Query("SELECT c FROM Category c WHERE c.user.id = :userId AND c.categoryType = 'EXPENSE' AND c.isActive = true")
    fun findExpenseCategories(@Param("userId") userId: Long): List<Category>
    
    // ========== System & Default Categories ==========
    
    /**
     * Finds system categories.
     */
    fun findAllByUserIdAndIsSystemTrue(userId: Long): List<Category>
    
    /**
     * Finds default categories.
     */
    fun findAllByUserIdAndIsDefaultTrue(userId: Long): List<Category>
    
    /**
     * Finds custom (non-system) categories.
     */
    fun findAllByUserIdAndIsSystemFalse(userId: Long): List<Category>
    
    /**
     * Finds the default category for a user.
     */
    fun findFirstByUserIdAndIsDefaultTrue(userId: Long): Optional<Category>
    
    // ========== Hierarchy Queries ==========
    
    /**
     * Finds parent categories (categories without a parent).
     */
    fun findAllByUserIdAndParentCategoryIsNull(userId: Long): List<Category>
    
    /**
     * Finds subcategories of a parent category.
     */
    fun findAllByUserIdAndParentCategoryId(userId: Long, parentId: Long): List<Category>
    
    /**
     * Finds all parent categories with their subcategories.
     */
    @Query("""
        SELECT c FROM Category c 
        LEFT JOIN FETCH c.subCategories 
        WHERE c.user.id = :userId 
        AND c.parentCategory IS NULL
        ORDER BY c.displayOrder
    """)
    fun findAllParentCategoriesWithSubcategories(@Param("userId") userId: Long): List<Category>
    
    // ========== Budgeting Queries ==========
    
    /**
     * Finds budgetable categories.
     */
    fun findAllByUserIdAndIsBudgetableTrue(userId: Long): List<Category>
    
    /**
     * Finds categories with default budget amount set.
     */
    @Query("SELECT c FROM Category c WHERE c.user.id = :userId AND c.defaultBudgetAmount IS NOT NULL")
    fun findCategoriesWithDefaultBudget(@Param("userId") userId: Long): List<Category>
    
    // ========== Usage Statistics ==========
    
    /**
     * Finds most used categories.
     */
    @Query("""
        SELECT c FROM Category c 
        WHERE c.user.id = :userId 
        AND c.isActive = true
        ORDER BY c.transactionCount DESC, c.totalSpent DESC
    """)
    fun findMostUsedCategories(@Param("userId") userId: Long): List<Category>
    
    /**
     * Finds least used categories.
     */
    @Query("""
        SELECT c FROM Category c 
        WHERE c.user.id = :userId 
        AND c.isActive = true
        ORDER BY c.transactionCount ASC, c.lastUsedAt ASC NULLS FIRST
    """)
    fun findLeastUsedCategories(@Param("userId") userId: Long): List<Category>
    
    /**
     * Finds unused categories (no transactions).
     */
    fun findAllByUserIdAndTransactionCountEquals(userId: Long, count: Long = 0): List<Category>
    
    /**
     * Finds categories by spending range.
     */
    @Query("""
        SELECT c FROM Category c 
        WHERE c.user.id = :userId 
        AND c.totalSpent BETWEEN :minSpent AND :maxSpent
        ORDER BY c.totalSpent DESC
    """)
    fun findCategoriesBySpendingRange(
        @Param("userId") userId: Long,
        @Param("minSpent") minSpent: Double,
        @Param("maxSpent") maxSpent: Double
    ): List<Category>
    
    /**
     * Finds top spending categories.
     */
    @Query("""
        SELECT c FROM Category c 
        WHERE c.user.id = :userId 
        AND c.categoryType = 'EXPENSE'
        AND c.totalSpent > 0
        ORDER BY c.totalSpent DESC
    """)
    fun findTopSpendingCategories(@Param("userId") userId: Long): List<Category>
    
    // ========== Search ==========
    
    /**
     * Searches categories by name or description.
     */
    @Query("""
        SELECT c FROM Category c 
        WHERE c.user.id = :userId 
        AND (
            LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(c.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        )
    """)
    fun searchCategories(
        @Param("userId") userId: Long,
        @Param("searchTerm") searchTerm: String
    ): List<Category>
    
    // ========== Ordering ==========
    
    /**
     * Finds categories ordered by display order.
     */
    @Query("""
        SELECT c FROM Category c 
        WHERE c.user.id = :userId 
        AND c.isActive = true
        ORDER BY c.displayOrder, c.name
    """)
    fun findAllOrderedByDisplayOrder(@Param("userId") userId: Long): List<Category>
    
    /**
     * Gets max display order for a user.
     */
    @Query("SELECT COALESCE(MAX(c.displayOrder), 0) FROM Category c WHERE c.user.id = :userId")
    fun getMaxDisplayOrder(@Param("userId") userId: Long): Int
    
    // ========== Statistics & Analytics ==========
    
    /**
     * Gets category statistics.
     */
    @Query("""
        SELECT new map(
            c.id as categoryId,
            c.name as categoryName,
            c.categoryType as categoryType,
            c.transactionCount as transactionCount,
            c.totalSpent as totalSpent,
            c.averageTransaction as averageTransaction
        )
        FROM Category c 
        WHERE c.user.id = :userId 
        AND c.isActive = true
        ORDER BY c.totalSpent DESC
    """)
    fun getCategoryStatistics(@Param("userId") userId: Long): List<Map<String, Any>>
    
    /**
     * Gets spending distribution by category.
     */
    @Query("""
        SELECT new map(
            c.id as categoryId,
            c.name as categoryName,
            c.totalSpent as amount,
            (c.totalSpent / (SELECT SUM(cat.totalSpent) FROM Category cat 
                WHERE cat.user.id = :userId AND cat.categoryType = 'EXPENSE') * 100) as percentage
        )
        FROM Category c 
        WHERE c.user.id = :userId 
        AND c.categoryType = 'EXPENSE'
        AND c.totalSpent > 0
        ORDER BY c.totalSpent DESC
    """)
    fun getSpendingDistribution(@Param("userId") userId: Long): List<Map<String, Any>>
    
    /**
     * Counts categories by user.
     */
    fun countByUserId(userId: Long): Long
    
    /**
     * Counts active categories by user.
     */
    fun countByUserIdAndIsActiveTrue(userId: Long): Long
    
    /**
     * Counts categories by type.
     */
    fun countByUserIdAndCategoryType(userId: Long, categoryType: CategoryType): Long
    
    /**
     * Gets total spending across all categories.
     */
    @Query("""
        SELECT COALESCE(SUM(c.totalSpent), 0) 
        FROM Category c 
        WHERE c.user.id = :userId 
        AND c.categoryType = 'EXPENSE'
    """)
    fun getTotalSpending(@Param("userId") userId: Long): Double
    
    /**
     * Gets average transaction amount across all categories.
     */
    @Query("""
        SELECT AVG(c.averageTransaction) 
        FROM Category c 
        WHERE c.user.id = :userId 
        AND c.averageTransaction IS NOT NULL
    """)
    fun getOverallAverageTransaction(@Param("userId") userId: Long): Double?
    
    // ========== Color & Icon Management ==========
    
    /**
     * Finds categories by color.
     */
    fun findAllByUserIdAndColor(userId: Long, color: String): List<Category>
    
    /**
     * Finds categories by icon.
     */
    fun findAllByUserIdAndIcon(userId: Long, icon: String): List<Category>
    
    /**
     * Finds categories without icons.
     */
    fun findAllByUserIdAndIconIsNull(userId: Long): List<Category>
    
    // ========== Validation & Recommendations ==========
    
    /**
     * Finds categories that can be safely deleted (no transactions or budgets).
     */
    @Query("""
        SELECT c FROM Category c 
        WHERE c.user.id = :userId 
        AND c.transactionCount = 0
        AND c.isSystem = false
        AND c.isDefault = false
        AND NOT EXISTS (
            SELECT 1 FROM Budget b WHERE b.category.id = c.id
        )
    """)
    fun findDeletableCategories(@Param("userId") userId: Long): List<Category>
    
    /**
     * Finds similar categories (for merge suggestions).
     */
    @Query("""
        SELECT c FROM Category c 
        WHERE c.user.id = :userId 
        AND c.id != :excludeId
        AND (
            LOWER(c.name) LIKE LOWER(CONCAT('%', :namePart, '%'))
            OR SOUNDEX(c.name) = SOUNDEX(:namePart)
        )
    """)
    fun findSimilarCategories(
        @Param("userId") userId: Long,
        @Param("namePart") namePart: String,
        @Param("excludeId") excludeId: Long
    ): List<Category>
    
    /**
     * Finds inactive categories with recent activity.
     */
    @Query("""
        SELECT c FROM Category c 
        WHERE c.user.id = :userId 
        AND c.isActive = false
        AND c.lastUsedAt >= :thresholdDate
    """)
    fun findInactiveCategoriesWithRecentActivity(
        @Param("userId") userId: Long,
        @Param("thresholdDate") thresholdDate: java.time.LocalDateTime
    ): List<Category>
    
    /**
     * Finds categories that might need budget setup.
     */
    @Query("""
        SELECT c FROM Category c 
        WHERE c.user.id = :userId 
        AND c.categoryType = 'EXPENSE'
        AND c.isBudgetable = true
        AND c.transactionCount > 0
        AND NOT EXISTS (
            SELECT 1 FROM Budget b 
            WHERE b.category.id = c.id 
            AND b.isActive = true
        )
        ORDER BY c.transactionCount DESC
    """)
    fun findCategoriesNeedingBudget(@Param("userId") userId: Long): List<Category>
    
    /**
     * Gets category usage summary for insights.
     */
    @Query("""
        SELECT new map(
            COUNT(c) as totalCategories,
            SUM(CASE WHEN c.isActive = true THEN 1 ELSE 0 END) as activeCategories,
            SUM(CASE WHEN c.transactionCount = 0 THEN 1 ELSE 0 END) as unusedCategories,
            SUM(CASE WHEN c.categoryType = 'EXPENSE' THEN 1 ELSE 0 END) as expenseCategories,
            SUM(CASE WHEN c.categoryType = 'INCOME' THEN 1 ELSE 0 END) as incomeCategories,
            AVG(c.transactionCount) as averageTransactionCount
        )
        FROM Category c 
        WHERE c.user.id = :userId
    """)
    fun getCategoryUsageSummary(@Param("userId") userId: Long): Map<String, Any>
}