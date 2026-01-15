package com.finance.tracker.domain.entities

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Transaction entity representing a financial transaction.
 */
@Entity
@Table(
    name = "transactions",
    indexes = [
        Index(name = "idx_transaction_user_date", columnList = "user_id,date"),
        Index(name = "idx_transaction_category", columnList = "category_id"),
        Index(name = "idx_transaction_type", columnList = "transaction_type"),
        Index(name = "idx_transaction_account", columnList = "account_id")
    ]
)
data class Transaction(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    var category: Category,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    var account: Account? = null,
    
    @Column(nullable = false)
    var amount: Double,
    
    @Column(nullable = false, length = 500)
    var description: String,
    
    @Column(nullable = false)
    var date: LocalDate,
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var transactionType: TransactionType,
    
    @Column(length = 50)
    var paymentMethod: String? = null,
    
    @Column(length = 100)
    var reference: String? = null,
    
    @Column(length = 500)
    var notes: String? = null,
    
    @Column(length = 255)
    var location: String? = null,
    
    @ElementCollection
    @CollectionTable(name = "transaction_tags", joinColumns = [JoinColumn(name = "transaction_id")])
    @Column(name = "tag")
    var tags: MutableSet<String> = mutableSetOf(),
    
    // Recurring Transaction Fields
    @Column(nullable = false)
    var isRecurring: Boolean = false,
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    var recurrencePattern: RecurrencePattern? = null,
    
    @Column
    var recurrenceEndDate: LocalDate? = null,
    
    @Column
    var parentTransactionId: Long? = null,
    
    // Attachment Fields
    @Column(length = 500)
    var receiptUrl: String? = null,
    
    @Column
    var hasAttachment: Boolean = false,
    
    // Status and Flags
    @Column(nullable = false)
    var isPending: Boolean = false,
    
    @Column(nullable = false)
    var isVerified: Boolean = true,
    
    @Column(nullable = false)
    var isFlagged: Boolean = false,
    
    @Column(length = 200)
    var flagReason: String? = null,
    
    // Audit Fields
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),
    
    @Column
    var deletedAt: LocalDateTime? = null
) {
    val isIncome: Boolean
        get() = transactionType == TransactionType.INCOME
    
    val isExpense: Boolean
        get() = transactionType == TransactionType.EXPENSE
    
    val isTransfer: Boolean
        get() = transactionType == TransactionType.TRANSFER
    
    fun getFormattedAmount(): String {
        return String.format("%.2f", amount)
    }
    
    fun getSignedAmount(): Double {
        return when (transactionType) {
            TransactionType.INCOME -> amount
            TransactionType.EXPENSE -> -amount
            TransactionType.TRANSFER -> 0.0
        }
    }
    
    fun addTag(tag: String) {
        tags.add(tag.lowercase().trim())
    }
    
    fun removeTag(tag: String) {
        tags.remove(tag.lowercase().trim())
    }
    
    fun hasTag(tag: String): Boolean {
        return tags.contains(tag.lowercase().trim())
    }
    
    fun flag(reason: String) {
        isFlagged = true
        flagReason = reason
    }
    
    fun unflag() {
        isFlagged = false
        flagReason = null
    }
    
    fun softDelete() {
        deletedAt = LocalDateTime.now()
    }
    
    fun restore() {
        deletedAt = null
    }
    
    fun isDeleted(): Boolean {
        return deletedAt != null
    }
    
    fun isInCurrentMonth(): Boolean {
        val now = LocalDate.now()
        return date.year == now.year && date.monthValue == now.monthValue
    }
    
    @PreUpdate
    fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Transaction) return false
        return id == other.id
    }
    
    override fun hashCode(): Int {
        return id.hashCode()
    }
    
    override fun toString(): String {
        return "Transaction(id=$id, amount=$amount, description='$description', " +
               "type=$transactionType, date=$date, category=${category.name})"
    }
}

/**
 * Enum representing transaction types.
 */
enum class TransactionType {
    INCOME,
    EXPENSE,
    TRANSFER
}

/**
 * Enum representing recurrence patterns.
 */
enum class RecurrencePattern {
    DAILY,
    WEEKLY,
    BI_WEEKLY,
    MONTHLY,
    QUARTERLY,
    SEMI_ANNUALLY,
    ANNUALLY
}