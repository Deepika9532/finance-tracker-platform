package com.finance.tracker.infrastructure.ml.models

import java.time.LocalDateTime
import java.util.*

// Request models
data class PredictionRequest(
    val userId: String,
    val transactionData: List<Map<String, Any>>,
    val predictionType: String = "spending"
)

data class BatchPredictionRequest(
    val userId: String,
    val transactions: List<Map<String, Any>>,
    val predictionTypes: List<String> = listOf("spending", "anomaly")
)

data class TimeSeriesPredictionRequest(
    val userId: String,
    val historicalData: List<Map<String, Any>>,
    val forecastPeriod: Int = 30,
    val predictionType: String = "spending"
)

data class ModelTrainingRequest(
    val userId: String,
    val trainingData: List<Map<String, Any>>,
    val modelType: String = "spending_predictor",
    val hyperparameters: Map<String, Any> = emptyMap()
)

data class FeatureImportanceRequest(
    val userId: String,
    val modelId: String,
    val features: List<String>? = null
)

data class AnomalyDetectionRequest(
    val userId: String,
    val transactionData: List<Map<String, Any>>,
    val threshold: Double = 0.75
)

// Response models
data class PredictionResponse(
    val userId: String,
    val predictions: List<Map<String, Any>>,
    val confidence: Double,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

data class BatchPredictionResponse(
    val userId: String,
    val predictions: List<Map<String, Any>>,
    val totalProcessed: Int,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

data class TimeSeriesPredictionResponse(
    val userId: String,
    val predictions: List<Map<String, Any>>,
    val confidence: Double,
    val forecastPeriod: Int,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

data class ModelTrainingResponse(
    val userId: String,
    val modelId: String,
    val status: String,
    val metrics: Map<String, Any> = emptyMap(),
    val trainedAt: LocalDateTime = LocalDateTime.now()
)

data class FeatureImportanceResponse(
    val userId: String,
    val modelId: String,
    val featureImportance: Map<String, Double>,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

data class AnomalyDetectionResponse(
    val userId: String,
    val anomalies: List<Map<String, Any>>,
    val anomalyCount: Int,
    val confidence: Double,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

data class ModelPerformanceMetrics(
    val modelId: String,
    val userId: String,
    val accuracy: Double,
    val precision: Double,
    val recall: Double,
    val f1Score: Double,
    val lastUpdated: LocalDateTime = LocalDateTime.now()
)

data class ModelInfo(
    val modelId: String,
    val modelType: String,
    val predictionType: PredictionType,
    val accuracy: Double,
    val createdAt: java.time.Instant,
    val lastUpdated: java.time.Instant,
    val trainingSamples: Int
)

enum class PredictionType {
    SPENDING_FORECAST,
    ANOMALY_DETECTION,
    CATEGORY_CLASSIFICATION,
    BUDGET_OPTIMIZATION,
    SAVINGS_PREDICTION
}