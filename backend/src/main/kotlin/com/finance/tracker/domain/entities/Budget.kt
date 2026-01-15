package com.finance.tracker.domain.entities

import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * Budget entity representing a user's budget for a category.
 */
@Entity
@Table(
    name = "budgets",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_budget_user_category_month_year",
            columnNames = ["user_id", "category_id", "month", "year"]
        )
    ],
    indexes = [
        Index(name = "idx_budget_user", columnList = "user_id"),
        Index(name = "idx_budget_category", columnList = "category_id"),
        Index(name = "idx_budget_month_year", columnList = "month,year")
    ]
)
data class Budget(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    var category: Category,
    
    @Embedded
    var amount: Money,
    
    @Column(nullable = false)
    var month: Int,
    
    @Column(nullable = false)
    var year: Int,
    
    @Column
    var spentAmount: Double? = 0.0,
    
    @Column(length = 500)
    var notes: String? = null,
    
    // Alert Thresholds
    @Column(nullable = false)
    var warningThreshold: Double = 90.0, // Percentage
    
    @Column(nullable = false)
    var criticalThreshold: Double = 100.0, // Percentage
    
    @Column(nullable = false)
    var alertsEnabled: Boolean = true,
    
    // Status Flags
    @Column(nullable = false)
    var isActive: Boolean = true,
    
    @Column(nullable = false)
    var isExceeded: Boolean = false,
    
    @Column
    var exceededAt: LocalDateTime? = null,
    
    @Column(nullable = false)
    var isWarning: Boolean = false,
    
    @Column
    var warningTriggeredAt: LocalDateTime? = null,
    
    // Rollover Settings
    @Column(nullable = false)
    var rolloverEnabled: Boolean = false,
    
    @Column
    var rolloverAmount: Double? = null,
    
    // Audit Fields
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),
    
    @Column
    var deletedAt: LocalDateTime? = null
) {
    init {
        require(month in 1..12) { "Month must be between 1 and 12" }
        require(year >= 2000) { "Year must be >= 2000" }
        require(warningThreshold in 0.0..100.0) { "Warning threshold must be between 0 and 100" }
        require(criticalThreshold in 0.0..200.0) { "Critical threshold must be between 0 and 200" }
    }
    
    val remainingAmount: Double
        get() = amount.value - (spentAmount ?: 0.0)
    
    val percentageUsed: Double
        get() {
            if (amount.value <= 0) return 0.0
            return ((spentAmount ?: 0.0) / amount.value) * 100
        }
    
    val isOverBudget: Boolean
        get() = percentageUsed >= 100.0
    
    val isNearLimit: Boolean
        get() = percentageUsed >= warningThreshold && !isOverBudget
    
    fun addSpending(transactionAmount: Double) {
        spentAmount = (spentAmount ?: 0.0) + transactionAmount
        checkThresholds()
    }
    
    fun removeSpending(transactionAmount: Double) {
        spentAmount = ((spentAmount ?: 0.0) - transactionAmount).coerceAtLeast(0.0)
        checkThresholds()
    }
    
    fun checkThresholds() {
        val percentage = percentageUsed
        
        // Check exceeded threshold
        if (percentage >= criticalThreshold && !isExceeded) {
            isExceeded = true
            exceededAt = LocalDateTime.now()
        } else if (percentage < criticalThreshold && isExceeded) {
            isExceeded = false
            exceededAt = null
        }
        
        // Check warning threshold
        if (percentage >= warningThreshold && percentage < criticalThreshold && !isWarning) {
            isWarning = true
            warningTriggeredAt = LocalDateTime.now()
        } else if ((percentage < warningThreshold || percentage >= criticalThreshold) && isWarning) {
            isWarning = false
            warningTriggeredAt = null
        }
    }
    
    fun resetSpending() {
        spentAmount = 0.0
        isExceeded = false
        exceededAt = null
        isWarning = false
        warningTriggeredAt = null
    }
    
    fun updateAmount(newAmount: Double) {
        amount = Money(newAmount, amount.currency)
        checkThresholds()
    }
    
    fun getSeverity(): BudgetSeverity {
        return when {
            !isActive -> BudgetSeverity.INACTIVE
            isExceeded -> BudgetSeverity.CRITICAL
            isWarning -> BudgetSeverity.WARNING
            percentageUsed >= 50 -> BudgetSeverity.MODERATE
            else -> BudgetSeverity.NORMAL
        }
    }
    
    fun getMonthYearString(): String {
        return String.format("%04d-%02d", year, month)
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
    
    @PreUpdate
    fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Budget) return false
        return id == other.id
    }
    
    override fun hashCode(): Int {
        return id.hashCode()
    }
    
    override fun toString(): String {
        return "Budget(id=$id, category=${category.name}, amount=${amount.value}, " +
               "month=$month, year=$year, spent=$spentAmount, percentage=${"%.2f".format(percentageUsed)}%)"
    }
}

/**
 * Value object representing monetary amount.
 */
@Embeddable
data class Money(
    @Column(nullable = false)
    val value: Double,
    
    @Column(nullable = false, length = 10)
    val currency: String = "USD"
) {
    init {
        require(value >= 0) { "Money value must be non-negative" }
        require(currency.isNotBlank()) { "Currency must not be blank" }
    }
    
    fun format(): String {
        return String.format("%.2f %s", value, currency)
    }
    
    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "Cannot add different currencies" }
        return Money(value + other.value, currency)
    }
    
    operator fun minus(other: Money): Money {
        require(currency == other.currency) { "Cannot subtract different currencies" }
        return Money((value - other.value).coerceAtLeast(0.0), currency)
    }
}

/**
 * Enum representing budget severity levels.
 */
enum class BudgetSeverity {
    NORMAL,
    MODERATE,
    WARNING,
    CRITICAL,
    INACTIVE
}