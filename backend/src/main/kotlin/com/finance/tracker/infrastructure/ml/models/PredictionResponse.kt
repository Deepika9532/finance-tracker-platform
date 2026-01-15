// src/main/kotlin/com/finance/tracker/infrastructure/ml/models/PredictionResponse.kt
package com.finance.tracker.infrastructure.ml.models

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.*

/**
 * Response model from ML prediction service
 */
data class PredictionResponse(
    @JsonProperty("prediction_id")
    val predictionId: UUID = UUID.randomUUID(),
    
    @JsonProperty("user_id")
    val userId: UUID,
    
    @JsonProperty("prediction_type")
    val predictionType: PredictionType,
    
    @JsonProperty("predicted_amount")
    val predictedAmount: BigDecimal,
    
    @JsonProperty("confidence_score")
    val confidenceScore: Double,
    
    @JsonProperty("target_date")
    val targetDate: LocalDate,
    
    @JsonProperty("algorithm")
    val algorithm: String,
    
    @JsonProperty("model_version")
    val modelVersion: String,
    
    @JsonProperty("features_used")
    val featuresUsed: Map<String, Any> = emptyMap(),
    
    @JsonProperty("confidence_interval")
    val confidenceInterval: ConfidenceInterval? = null,
    
    @JsonProperty("feature_importance")
    val featureImportance: Map<String, Double>? = null,
    
    @JsonProperty("prediction_metadata")
    val predictionMetadata: PredictionMetadata,
    
    @JsonProperty("timestamp")
    val timestamp: Instant = Instant.now()
)

/**
 * Confidence interval for predictions
 */
data class ConfidenceInterval(
    @JsonProperty("lower_bound")
    val lowerBound: BigDecimal,
    
    @JsonProperty("upper_bound")
    val upperBound: BigDecimal,
    
    @JsonProperty("confidence_level")
    val confidenceLevel: Double = 0.95
)

/**
 * Metadata about the prediction
 */
data class PredictionMetadata(
    @JsonProperty("training_samples")
    val trainingSamples: Int,
    
    @JsonProperty("model_accuracy")
    val modelAccuracy: Double? = null,
    
    @JsonProperty("cross_validation_score")
    val crossValidationScore: Double? = null,
    
    @JsonProperty("processing_time_ms")
    val processingTimeMs: Long,
    
    @JsonProperty("data_quality_score")
    val dataQualityScore: Double? = null,
    
    @JsonProperty("warnings")
    val warnings: List<String> = emptyList()
)

/**
 * Batch prediction response
 */
data class BatchPredictionResponse(
    @JsonProperty("predictions")
    val predictions: List<PredictionResponse>,
    
    @JsonProperty("total_predictions")
    val totalPredictions: Int,
    
    @JsonProperty("successful_predictions")
    val successfulPredictions: Int,
    
    @JsonProperty("failed_predictions")
    val failedPredictions: Int,
    
    @JsonProperty("errors")
    val errors: List<PredictionError> = emptyList(),
    
    @JsonProperty("total_processing_time_ms")
    val totalProcessingTimeMs: Long
)

/**
 * Prediction error information
 */
data class PredictionError(
    @JsonProperty("request_index")
    val requestIndex: Int,
    
    @JsonProperty("error_code")
    val errorCode: String,
    
    @JsonProperty("error_message")
    val errorMessage: String,
    
    @JsonProperty("user_id")
    val userId: UUID?
)

/**
 * Time series prediction response
 */
data class TimeSeriesPredictionResponse(
    @JsonProperty("user_id")
    val userId: UUID,
    
    @JsonProperty("prediction_type")
    val predictionType: PredictionType,
    
    @JsonProperty("predictions")
    val predictions: List<TimeSeriesDataPoint>,
    
    @JsonProperty("algorithm")
    val algorithm: String,
    
    @JsonProperty("model_version")
    val modelVersion: String,
    
    @JsonProperty("overall_confidence")
    val overallConfidence: Double,
    
    @JsonProperty("trend_analysis")
    val trendAnalysis: TrendAnalysis,
    
    @JsonProperty("seasonality_detected")
    val seasonalityDetected: Boolean = false,
    
    @JsonProperty("timestamp")
    val timestamp: Instant = Instant.now()
)

/**
 * Time series data point
 */
data class TimeSeriesDataPoint(
    @JsonProperty("date")
    val date: LocalDate,
    
    @JsonProperty("predicted_amount")
    val predictedAmount: BigDecimal,
    
    @JsonProperty("confidence_score")
    val confidenceScore: Double,
    
    @JsonProperty("lower_bound")
    val lowerBound: BigDecimal? = null,
    
    @JsonProperty("upper_bound")
    val upperBound: BigDecimal? = null
)

/**
 * Trend analysis information
 */
data class TrendAnalysis(
    @JsonProperty("trend_direction")
    val trendDirection: TrendDirection,
    
    @JsonProperty("trend_strength")
    val trendStrength: Double,
    
    @JsonProperty("average_change_percent")
    val averageChangePercent: Double,
    
    @JsonProperty("volatility")
    val volatility: Double
)

/**
 * Trend direction enum
 */
enum class TrendDirection {
    @JsonProperty("increasing")
    INCREASING,
    
    @JsonProperty("decreasing")
    DECREASING,
    
    @JsonProperty("stable")
    STABLE
}

/**
 * Model training response
 */
data class ModelTrainingResponse(
    @JsonProperty("model_id")
    val modelId: String,
    
    @JsonProperty("user_id")
    val userId: UUID,
    
    @JsonProperty("model_type")
    val modelType: String,
    
    @JsonProperty("training_accuracy")
    val trainingAccuracy: Double,
    
    @JsonProperty("validation_accuracy")
    val validationAccuracy: Double,
    
    @JsonProperty("training_samples")
    val trainingSamples: Int,
    
    @JsonProperty("validation_samples")
    val validationSamples: Int,
    
    @JsonProperty("training_time_ms")
    val trainingTimeMs: Long,
    
    @JsonProperty("model_parameters")
    val modelParameters: Map<String, Any> = emptyMap(),
    
    @JsonProperty("timestamp")
    val timestamp: Instant = Instant.now()
)

/**
 * Feature importance response
 */
data class FeatureImportanceResponse(
    @JsonProperty("user_id")
    val userId: UUID,
    
    @JsonProperty("prediction_type")
    val predictionType: PredictionType,
    
    @JsonProperty("feature_importance")
    val featureImportance: Map<String, Double>,
    
    @JsonProperty("top_features")
    val topFeatures: List<FeatureImportance>,
    
    @JsonProperty("model_id")
    val modelId: String,
    
    @JsonProperty("timestamp")
    val timestamp: Instant = Instant.now()
)

/**
 * Feature importance detail
 */
data class FeatureImportance(
    @JsonProperty("feature_name")
    val featureName: String,
    
    @JsonProperty("importance_score")
    val importanceScore: Double,
    
    @JsonProperty("rank")
    val rank: Int
)

/**
 * Anomaly detection response
 */
data class AnomalyDetectionResponse(
    @JsonProperty("user_id")
    val userId: UUID,
    
    @JsonProperty("anomalies_detected")
    val anomaliesDetected: List<AnomalyDetail>,
    
    @JsonProperty("total_transactions")
    val totalTransactions: Int,
    
    @JsonProperty("anomaly_count")
    val anomalyCount: Int,
    
    @JsonProperty("anomaly_rate")
    val anomalyRate: Double,
    
    @JsonProperty("detection_method")
    val detectionMethod: String,
    
    @JsonProperty("timestamp")
    val timestamp: Instant = Instant.now()
)

/**
 * Anomaly detail
 */
data class AnomalyDetail(
    @JsonProperty("date")
    val date: LocalDate,
    
    @JsonProperty("amount")
    val amount: BigDecimal,
    
    @JsonProperty("anomaly_score")
    val anomalyScore: Double,
    
    @JsonProperty("anomaly_type")
    val anomalyType: AnomalyType,
    
    @JsonProperty("expected_range")
    val expectedRange: ConfidenceInterval? = null,
    
    @JsonProperty("description")
    val description: String
)

/**
 * Anomaly type enum
 */
enum class AnomalyType {
    @JsonProperty("unusually_high")
    UNUSUALLY_HIGH,
    
    @JsonProperty("unusually_low")
    UNUSUALLY_LOW,
    
    @JsonProperty("unexpected_pattern")
    UNEXPECTED_PATTERN,
    
    @JsonProperty("outlier")
    OUTLIER
}

/**
 * Model performance metrics
 */
data class ModelPerformanceMetrics(
    @JsonProperty("accuracy")
    val accuracy: Double,
    
    @JsonProperty("precision")
    val precision: Double,
    
    @JsonProperty("recall")
    val recall: Double,
    
    @JsonProperty("f1_score")
    val f1Score: Double,
    
    @JsonProperty("mean_absolute_error")
    val meanAbsoluteError: Double? = null,
    
    @JsonProperty("root_mean_squared_error")
    val rootMeanSquaredError: Double? = null,
    
    @JsonProperty("r_squared")
    val rSquared: Double? = null
)