// src/main/kotlin/com/finance/tracker/infrastructure/ml/models/PredictionRequest.kt
package com.finance.tracker.infrastructure.ml.models

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

/**
 * Request model for ML prediction service
 */
data class PredictionRequest(
    @JsonProperty("user_id")
    val userId: UUID,
    
    @JsonProperty("prediction_type")
    val predictionType: PredictionType,
    
    @JsonProperty("category_id")
    val categoryId: UUID? = null,
    
    @JsonProperty("target_date")
    val targetDate: LocalDate,
    
    @JsonProperty("historical_data")
    val historicalData: List<HistoricalDataPoint>,
    
    @JsonProperty("features")
    val features: Map<String, Any> = emptyMap(),
    
    @JsonProperty("algorithm")
    val algorithm: String? = null,
    
    @JsonProperty("confidence_threshold")
    val confidenceThreshold: Double = 0.7
)

/**
 * Historical data point for predictions
 */
data class HistoricalDataPoint(
    @JsonProperty("date")
    val date: LocalDate,
    
    @JsonProperty("amount")
    val amount: BigDecimal,
    
    @JsonProperty("category_id")
    val categoryId: UUID? = null,
    
    @JsonProperty("type")
    val type: String,
    
    @JsonProperty("metadata")
    val metadata: Map<String, Any> = emptyMap()
)

/**
 * Types of predictions
 */
enum class PredictionType {
    @JsonProperty("expense")
    EXPENSE,
    
    @JsonProperty("income")
    INCOME,
    
    @JsonProperty("savings")
    SAVINGS,
    
    @JsonProperty("budget_utilization")
    BUDGET_UTILIZATION,
    
    @JsonProperty("category_spending")
    CATEGORY_SPENDING,
    
    @JsonProperty("monthly_total")
    MONTHLY_TOTAL
}

/**
 * Batch prediction request for multiple predictions
 */
data class BatchPredictionRequest(
    @JsonProperty("requests")
    val requests: List<PredictionRequest>,
    
    @JsonProperty("parallel_processing")
    val parallelProcessing: Boolean = true
)

/**
 * Time series prediction request
 */
data class TimeSeriesPredictionRequest(
    @JsonProperty("user_id")
    val userId: UUID,
    
    @JsonProperty("prediction_type")
    val predictionType: PredictionType,
    
    @JsonProperty("category_id")
    val categoryId: UUID? = null,
    
    @JsonProperty("start_date")
    val startDate: LocalDate,
    
    @JsonProperty("end_date")
    val endDate: LocalDate,
    
    @JsonProperty("historical_data")
    val historicalData: List<HistoricalDataPoint>,
    
    @JsonProperty("frequency")
    val frequency: PredictionFrequency = PredictionFrequency.DAILY,
    
    @JsonProperty("include_confidence_intervals")
    val includeConfidenceIntervals: Boolean = true
)

/**
 * Prediction frequency for time series
 */
enum class PredictionFrequency {
    @JsonProperty("daily")
    DAILY,
    
    @JsonProperty("weekly")
    WEEKLY,
    
    @JsonProperty("monthly")
    MONTHLY
}

/**
 * Model training request
 */
data class ModelTrainingRequest(
    @JsonProperty("user_id")
    val userId: UUID,
    
    @JsonProperty("model_type")
    val modelType: String,
    
    @JsonProperty("training_data")
    val trainingData: List<HistoricalDataPoint>,
    
    @JsonProperty("hyperparameters")
    val hyperparameters: Map<String, Any> = emptyMap(),
    
    @JsonProperty("validation_split")
    val validationSplit: Double = 0.2
)

/**
 * Feature importance request
 */
data class FeatureImportanceRequest(
    @JsonProperty("user_id")
    val userId: UUID,
    
    @JsonProperty("prediction_type")
    val predictionType: PredictionType,
    
    @JsonProperty("model_id")
    val modelId: String? = null
)

/**
 * Anomaly detection request
 */
data class AnomalyDetectionRequest(
    @JsonProperty("user_id")
    val userId: UUID,
    
    @JsonProperty("transaction_data")
    val transactionData: List<HistoricalDataPoint>,
    
    @JsonProperty("sensitivity")
    val sensitivity: Double = 0.95,
    
    @JsonProperty("detection_method")
    val detectionMethod: String = "isolation_forest"
)