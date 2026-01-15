package com.finance.tracker.infrastructure.persistence.entity

import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Entity
@Table(
    name = "transactions",
    indexes = [
        Index(name = "idx_transaction_user", columnList = "user_id"),
        Index(name = "idx_transaction_category", columnList = "category_id"),
        Index(name = "idx_transaction_date", columnList = "transaction_date"),
        Index(name = "idx_transaction_type", columnList = "transaction_type")
    ]
)
@EntityListeners(AuditingEntityListener::class)
data class TransactionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    
    @Column(nullable = false, precision = 19, scale = 2)
    val amount: BigDecimal,
    
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    val transactionType: TransactionType,
    
    @Column(nullable = false, length = 200)
    val description: String,
    
    @Column(name = "transaction_date", nullable = false)
    val transactionDate: Instant,
    
    @Column(length = 100)
    val merchant: String? = null,
    
    @Column(columnDefinition = "TEXT")
    val notes: String? = null,
    
    @Column(name = "is_recurring", nullable = false)
    val isRecurring: Boolean = false,
    
    @Column(length = 50)
    val tags: String? = null, // Comma-separated tags
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: UserEntity,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    val category: CategoryEntity,
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now()
)

enum class TransactionType {
    INCOME,
    EXPENSE,
    TRANSFER
}