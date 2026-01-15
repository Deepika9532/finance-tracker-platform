package com.finance.tracker.infrastructure.persistence.entity

import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.Instant
import java.util.UUID

@Entity
@Table(
    name = "categories",
    indexes = [
        Index(name = "idx_category_user", columnList = "user_id"),
        Index(name = "idx_category_type", columnList = "category_type"),
        Index(name = "idx_category_parent", columnList = "parent_id")
    ]
)
@EntityListeners(AuditingEntityListener::class)
data class CategoryEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    
    @Column(nullable = false, length = 100)
    val name: String,
    
    @Enumerated(EnumType.STRING)
    @Column(name = "category_type", nullable = false, length = 20)
    val categoryType: CategoryType,
    
    @Column(length = 7) // For hex color codes like #FF5733
    val color: String? = null,
    
    @Column(length = 50)
    val icon: String? = null,
    
    @Column(columnDefinition = "TEXT")
    val description: String? = null,
    
    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true,
    
    @Column(name = "is_system", nullable = false)
    val isSystem: Boolean = false, // System categories cannot be deleted
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: UserEntity,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    val parent: CategoryEntity? = null, // For subcategories
    
    @OneToMany(mappedBy = "parent", cascade = [CascadeType.ALL])
    val subcategories: MutableList<CategoryEntity> = mutableListOf(),
    
    @OneToMany(mappedBy = "category", cascade = [CascadeType.ALL])
    val transactions: MutableList<TransactionEntity> = mutableListOf(),
    
    @OneToMany(mappedBy = "category", cascade = [CascadeType.ALL])
    val budgets: MutableList<BudgetEntity> = mutableListOf(),
    
    @OneToMany(mappedBy = "category", cascade = [CascadeType.ALL])
    val predictions: MutableList<PredictionEntity> = mutableListOf(),
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now()
)

enum class CategoryType {
    INCOME,
    EXPENSE,
    BOTH
}