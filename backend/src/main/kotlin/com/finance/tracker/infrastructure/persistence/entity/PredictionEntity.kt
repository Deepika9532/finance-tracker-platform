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
    name = "predictions",
    indexes = [
        Index(name = "idx_prediction_user", columnList = "user_id"),
        Index(name = "idx_prediction_category", columnList = "category_id"),
        Index(name = "idx_prediction_type", columnList = "prediction_type"),
        Index(name = "idx_prediction_date", columnList = "prediction_date")
    ]
)
@EntityListeners(AuditingEntityListener::class)
data class PredictionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    
    @Enumerated(EnumType.STRING)
    @Column(name = "prediction_type", nullable = false, length = 50)
    val predictionType: PredictionType,
    
    @Column(name = "predicted_amount", precision = 19, scale = 2)
    val predictedAmount: BigDecimal? = null,
    
    @Column(name = "confidence_score", precision = 5, scale = 2)
    val confidenceScore: BigDecimal? = null,
    
    @Column(name = "prediction_date", nullable = false)
    val predictionDate: Instant,
    
    @Column(name = "target_period_start")
    val targetPeriodStart: Instant? = null,
    
    @Column(name = "target_period_end")
    val targetPeriodEnd: Instant? = null,
    
    @Column(columnDefinition = "TEXT")
    val metadata: String? = null, // JSON string for additional data
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: UserEntity,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    val category: CategoryEntity? = null,
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now()
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now()
)

enum class PredictionType {
    EXPENSE_FORECAST,
    INCOME_FORECAST,
    BUDGET_RISK,
    SAVINGS_PROJECTION,
    CATEGORY_SPENDING,
    CASH_FLOW
}