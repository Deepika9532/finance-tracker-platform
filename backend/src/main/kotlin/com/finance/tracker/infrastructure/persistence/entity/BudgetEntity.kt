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
    name = "budgets",
    indexes = [
        Index(name = "idx_budget_user", columnList = "user_id"),
        Index(name = "idx_budget_category", columnList = "category_id"),
        Index(name = "idx_budget_period", columnList = "period_type"),
        Index(name = "idx_budget_start_date", columnList = "start_date"),
        Index(name = "idx_budget_end_date", columnList = "end_date")
    ]
)
@EntityListeners(AuditingEntityListener::class)
data class BudgetEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    
    @Column(nullable = false, length = 100)
    val name: String,
    
    @Column(nullable = false, precision = 19, scale = 2)
    val amount: BigDecimal,
    
    @Column(name = "spent_amount", nullable = false, precision = 19, scale = 2)
    val spentAmount: BigDecimal = BigDecimal.ZERO,
    
    @Enumerated(EnumType.STRING)
    @Column(name = "period_type", nullable = false, length = 20)
    val periodType: BudgetPeriod,
    
    @Column(name = "start_date", nullable = false)
    val startDate: Instant,
    
    @Column(name = "end_date", nullable = false)
    val endDate: Instant,
    
    @Column(name = "alert_threshold", precision = 5, scale = 2)
    val alertThreshold: BigDecimal? = BigDecimal("80.00"), // Alert at 80% by default
    
    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true,
    
    @Column(name = "rollover_unused", nullable = false)
    val rolloverUnused: Boolean = false,
    
    @Column(columnDefinition = "TEXT")
    val notes: String? = null,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: UserEntity,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    val category: CategoryEntity? = null, // Null means overall budget
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now()
)

enum class BudgetPeriod {
    DAILY,
    WEEKLY,
    MONTHLY,
    QUARTERLY,
    YEARLY,
    CUSTOM
}