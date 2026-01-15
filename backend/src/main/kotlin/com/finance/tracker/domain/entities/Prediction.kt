package com.finance.tracker.domain.entities

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Prediction entity representing ML-generated financial predictions.
 */
@Entity
@Table(
    name = "predictions",
    indexes = [
        Index(name = "idx_prediction_user", columnList = "user_id"),
        Index(name = "idx_prediction_category", columnList = "category_id"),
        Index(name = "idx_prediction_type", columnList = "prediction_type"),
        Index(name = "idx_prediction_period", columnList = "prediction_period"),
        Index(name = "idx_prediction_date", columnList = "prediction_date")
    ]
)
data class Prediction(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    var category: Category? = null,
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    var predictionType: PredictionType,
    
    @Column(nullable = false)
    var predictedAmount: Double,
    
    @Column
    var confidenceScore: Double? = null,
    
    @Column(nullable = false)
    var predictionDate: LocalDate,
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var predictionPeriod: PredictionPeriod,
    
    @Column
    var actualAmount: Double? = null,
    
    @Column
    var accuracy: Double? = null,
    
    @Column(length = 50)
    var modelVersion: String? = null,
    
    @Column(length = 100)
    var algorithm: String? = null,
    
    @ElementCollection
    @CollectionTable(
        name = "prediction_features",
        joinColumns = [JoinColumn(name = "prediction_id")]
    )
    @MapKeyColumn(name = "feature_name")
    @Column(name = "feature_value")
    var features: MutableMap<String, Double> = mutableMapOf(),
    
    @Column(columnDefinition = "TEXT")
    var metadata: String? = null,
    
    @Column(nullable = false)
    var isActive: Boolean = true,
    
    @Column(nullable = false)
    var isValidated: Boolean = false,
    
    @Column
    var validatedAt: LocalDateTime? = null,
    
    @Column(length = 500)
    var notes: String? = null,
    
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    val errorMargin: Double?
        get() {
            if (actualAmount == null) return null
            return kotlin.math.abs(predictedAmount - actualAmount!!)
        }
    
    val errorPercentage: Double?
        get() {
            if (actualAmount == null || actualAmount == 0.0) return null
            return (errorMargin!! / actualAmount!!) * 100
        }
    
    val isAccurate: Boolean
        get() {
            if (accuracy == null) return false
            return accuracy!! >= 80.0
        }
    
    val isPredictionReliable: Boolean
        get() {
            if (confidenceScore == null) return false
            return confidenceScore!! >= 0.7
        }
    
    fun validate(actual: Double) {
        actualAmount = actual
        accuracy = calculateAccuracy(predictedAmount, actual)
        isValidated = true
        validatedAt = LocalDateTime.now()
    }
    
    private fun calculateAccuracy(predicted: Double, actual: Double): Double {
        if (actual == 0.0) return if (predicted == 0.0) 100.0 else 0.0
        val error = kotlin.math.abs(predicted - actual) / actual
        return ((1 - error) * 100).coerceIn(0.0, 100.0)
    }
    
    fun addFeature(name: String, value: Double) {
        features[name] = value
    }
    
    fun getFeature(name: String): Double? {
        return features[name]
    }
    
    fun getPeriodDescription(): String {
        return when (predictionPeriod) {
            PredictionPeriod.DAILY -> "Today"
            PredictionPeriod.WEEKLY -> "This Week"
            PredictionPeriod.MONTHLY -> "This Month"
            PredictionPeriod.QUARTERLY -> "This Quarter"
            PredictionPeriod.YEARLY -> "This Year"
        }
    }
    
    fun getFormattedAmount(): String {
        return String.format("%.2f", predictedAmount)
    }
    
    fun getConfidenceLevel(): String {
        return when {
            confidenceScore == null -> "Unknown"
            confidenceScore!! >= 0.9 -> "Very High"
            confidenceScore!! >= 0.7 -> "High"
            confidenceScore!! >= 0.5 -> "Medium"
            confidenceScore!! >= 0.3 -> "Low"
            else -> "Very Low"
        }
    }
    
    fun deactivate() {
        isActive = false
    }
    
    fun activate() {
        isActive = true
    }
    
    @PreUpdate
    fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Prediction) return false
        return id == other.id
    }
    
    override fun hashCode(): Int {
        return id.hashCode()
    }
    
    override fun toString(): String {
        return "Prediction(id=$id, type=$predictionType, amount=$predictedAmount, " +
               "period=$predictionPeriod, confidence=$confidenceScore, date=$predictionDate)"
    }
}

/**
 * Enum representing prediction types.
 */
enum class PredictionType {
    SPENDING_FORECAST,
    INCOME_FORECAST,
    CATEGORY_SPENDING,
    BUDGET_UTILIZATION,
    SAVINGS_PROJECTION,
    ANOMALY_DETECTION,
    CASH_FLOW_PREDICTION,
    EXPENSE_PATTERN
}

/**
 * Enum representing prediction time periods.
 */
enum class PredictionPeriod {
    DAILY,
    WEEKLY,
    MONTHLY,
    QUARTERLY,
    YEARLY
}