package com.finance.tracker.domain.entities

import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * Category entity representing a transaction category.
 */
@Entity
@Table(
    name = "categories",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_category_user_name",
            columnNames = ["user_id", "name"]
        )
    ],
    indexes = [
        Index(name = "idx_category_user", columnList = "user_id"),
        Index(name = "idx_category_type", columnList = "category_type"),
        Index(name = "idx_category_parent", columnList = "parent_category_id")
    ]
)
data class Category(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,
    
    @Column(nullable = false, length = 100)
    var name: String,
    
    @Column(length = 500)
    var description: String? = null,
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var categoryType: CategoryType,
    
    @Column(length = 50)
    var icon: String? = null,
    
    @Column(length = 20)
    var color: String? = null,
    
    // Hierarchy Support
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_category_id")
    var parentCategory: Category? = null,
    
    @OneToMany(mappedBy = "parentCategory", cascade = [CascadeType.ALL])
    var subCategories: MutableList<Category> = mutableListOf(),
    
    // Display Settings
    @Column(nullable = false)
    var displayOrder: Int = 0,
    
    @Column(nullable = false)
    var isActive: Boolean = true,
    
    @Column(nullable = false)
    var isDefault: Boolean = false,
    
    @Column(nullable = false)
    var isSystem: Boolean = false,
    
    // Budget Settings
    @Column(nullable = false)
    var isBudgetable: Boolean = true,
    
    @Column
    var defaultBudgetAmount: Double? = null,
    
    // Usage Statistics
    @Column(nullable = false)
    var transactionCount: Long = 0,
    
    @Column
    var totalSpent: Double? = 0.0,
    
    @Column
    var averageTransaction: Double? = null,
    
    @Column
    var lastUsedAt: LocalDateTime? = null,
    
    // Audit Fields
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),
    
    @Column
    var deletedAt: LocalDateTime? = null,
    
    // Relationships
    @OneToMany(mappedBy = "category", cascade = [CascadeType.ALL])
    var transactions: MutableList<Transaction> = mutableListOf(),
    
    @OneToMany(mappedBy = "category", cascade = [CascadeType.ALL])
    var budgets: MutableList<Budget> = mutableListOf()
) {
    val isParentCategory: Boolean
        get() = subCategories.isNotEmpty()
    
    val isSubCategory: Boolean
        get() = parentCategory != null
    
    val fullPath: String
        get() {
            return if (parentCategory != null) {
                "${parentCategory!!.name} > $name"
            } else {
                name
            }
        }
    
    fun addSubCategory(subCategory: Category) {
        subCategory.parentCategory = this
        subCategories.add(subCategory)
    }
    
    fun removeSubCategory(subCategory: Category) {
        subCategory.parentCategory = null
        subCategories.remove(subCategory)
    }
    
    fun incrementTransactionCount() {
        transactionCount++
        lastUsedAt = LocalDateTime.now()
    }
    
    fun decrementTransactionCount() {
        if (transactionCount > 0) {
            transactionCount--
        }
    }
    
    fun updateSpendingStats(amount: Double) {
        totalSpent = (totalSpent ?: 0.0) + amount
        if (transactionCount > 0) {
            averageTransaction = totalSpent!! / transactionCount
        }
    }
    
    fun resetStats() {
        transactionCount = 0
        totalSpent = 0.0
        averageTransaction = null
    }
    
    fun softDelete() {
        deletedAt = LocalDateTime.now()
        isActive = false
    }
    
    fun restore() {
        deletedAt = null
        isActive = true
    }
    
    fun isDeleted(): Boolean {
        return deletedAt != null
    }
    
    fun canBeDeleted(): Boolean {
        return !isSystem && !isDefault && transactionCount == 0L
    }
    
    fun getDisplayIcon(): String {
        return icon ?: getDefaultIcon()
    }
    
    private fun getDefaultIcon(): String {
        return when (categoryType) {
            CategoryType.INCOME -> "💰"
            CategoryType.EXPENSE -> "💸"
            CategoryType.TRANSFER -> "🔄"
        }
    }
    
    @PreUpdate
    fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Category) return false
        return id == other.id
    }
    
    override fun hashCode(): Int {
        return id.hashCode()
    }
    
    override fun toString(): String {
        return "Category(id=$id, name='$name', type=$categoryType, " +
               "transactionCount=$transactionCount, isActive=$isActive)"
    }
}

/**
 * Enum representing category types.
 */
enum class CategoryType {
    INCOME,
    EXPENSE,
    TRANSFER
}