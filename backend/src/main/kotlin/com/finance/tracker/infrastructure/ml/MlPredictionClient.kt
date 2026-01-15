// src/main/kotlin/com/finance/tracker/infrastructure/ml/MlPredictionClient.kt
package com.finance.tracker.infrastructure.ml

import com.finance.tracker.infrastructure.ml.models.PredictionRequest
import com.finance.tracker.infrastructure.ml.models.BatchPredictionRequest
import com.finance.tracker.infrastructure.ml.models.TimeSeriesPredictionRequest
import com.finance.tracker.infrastructure.ml.models.ModelTrainingRequest
import com.finance.tracker.infrastructure.ml.models.FeatureImportanceRequest
import com.finance.tracker.infrastructure.ml.models.AnomalyDetectionRequest
import com.finance.tracker.infrastructure.ml.models.PredictionResponse
import com.finance.tracker.infrastructure.ml.models.BatchPredictionResponse
import com.finance.tracker.infrastructure.ml.models.TimeSeriesPredictionResponse
import com.finance.tracker.infrastructure.ml.models.ModelTrainingResponse
import com.finance.tracker.infrastructure.ml.models.FeatureImportanceResponse
import com.finance.tracker.infrastructure.ml.models.AnomalyDetectionResponse
import com.finance.tracker.infrastructure.ml.models.ModelPerformanceMetrics
import com.finance.tracker.infrastructure.ml.models.ModelInfo
import com.finance.tracker.infrastructure.ml.models.PredictionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.awaitExchange
import reactor.core.publisher.Mono
import java.time.Duration

/**
 * Client for communicating with the ML prediction service
 * This could be a separate Python/Flask service or integrated Kotlin ML service
 */
@Component
class MlPredictionClient(
    @Value("\${ml.service.base-url:http://localhost:5000}")
    private val mlServiceBaseUrl: String,
    
    @Value("\${ml.service.api-key:}")
    private val mlServiceApiKey: String,
    
    @Value("\${ml.service.timeout:30000}")
    private val timeoutMs: Long,
    
    private val webClientBuilder: WebClient.Builder
) {
    
    private val webClient: WebClient by lazy {
        webClientBuilder
            .baseUrl(mlServiceBaseUrl)
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
            .apply {
                if (mlServiceApiKey.isNotBlank()) {
                    defaultHeader("X-API-Key", mlServiceApiKey)
                }
            }
            .build()
    }
    
    /**
     * Make a single prediction
     */
    suspend fun predict(request: PredictionRequest): PredictionResponse = withContext(Dispatchers.IO) {
        webClient.post()
            .uri("/api/v1/predict")
            .bodyValue(request)
            .retrieve()
            .awaitBody<PredictionResponse>()
    }
    
    /**
     * Make batch predictions
     */
    suspend fun batchPredict(request: BatchPredictionRequest): BatchPredictionResponse = withContext(Dispatchers.IO) {
        webClient.post()
            .uri("/api/v1/predict/batch")
            .bodyValue(request)
            .retrieve()
            .awaitBody<BatchPredictionResponse>()
    }
    
    /**
     * Make time series predictions
     */
    suspend fun predictTimeSeries(request: TimeSeriesPredictionRequest): TimeSeriesPredictionResponse = withContext(Dispatchers.IO) {
        webClient.post()
            .uri("/api/v1/predict/timeseries")
            .bodyValue(request)
            .retrieve()
            .awaitBody<TimeSeriesPredictionResponse>()
    }
    
    /**
     * Train a new model
     */
    suspend fun trainModel(request: ModelTrainingRequest): ModelTrainingResponse = withContext(Dispatchers.IO) {
        webClient.post()
            .uri("/api/v1/model/train")
            .bodyValue(request)
            .retrieve()
            .awaitBody<ModelTrainingResponse>()
    }
    
    /**
     * Get feature importance
     */
    suspend fun getFeatureImportance(request: FeatureImportanceRequest): FeatureImportanceResponse = withContext(Dispatchers.IO) {
        webClient.post()
            .uri("/api/v1/model/feature-importance")
            .bodyValue(request)
            .retrieve()
            .awaitBody<FeatureImportanceResponse>()
    }
    
    /**
     * Detect anomalies in transaction data
     */
    suspend fun detectAnomalies(request: AnomalyDetectionRequest): AnomalyDetectionResponse = withContext(Dispatchers.IO) {
        webClient.post()
            .uri("/api/v1/anomaly/detect")
            .bodyValue(request)
            .retrieve()
            .awaitBody<AnomalyDetectionResponse>()
    }
    
    /**
     * Get model performance metrics
     */
    suspend fun getModelPerformance(userId: String, modelId: String): ModelPerformanceMetrics = withContext(Dispatchers.IO) {
        webClient.get()
            .uri("/api/v1/model/{userId}/{modelId}/performance", userId, modelId)
            .retrieve()
            .awaitBody<ModelPerformanceMetrics>()
    }
    
    /**
     * Check ML service health
     */
    suspend fun healthCheck(): Boolean = withContext(Dispatchers.IO) {
        try {
            webClient.get()
                .uri("/health")
                .retrieve()
                .awaitExchange { response ->
                    response.statusCode().is2xxSuccessful
                }
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Get available models for a user
     */
    suspend fun getAvailableModels(userId: String): List<ModelInfo> = withContext(Dispatchers.IO) {
        webClient.get()
            .uri("/api/v1/model/{userId}/available", userId)
            .retrieve()
            .awaitBody<List<ModelInfo>>()
    }
    
    /**
     * Delete a model
     */
    suspend fun deleteModel(userId: String, modelId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            webClient.delete()
                .uri("/api/v1/model/{userId}/{modelId}", userId, modelId)
                .retrieve()
                .awaitExchange { response ->
                    response.statusCode().is2xxSuccessful
                }
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Retrain an existing model with new data
     */
    suspend fun retrainModel(
        userId: String,
        modelId: String,
        trainingData: List<HistoricalDataPoint>
    ): ModelTrainingResponse = withContext(Dispatchers.IO) {
        webClient.post()
            .uri("/api/v1/model/{userId}/{modelId}/retrain", userId, modelId)
            .bodyValue(mapOf("training_data" to trainingData))
            .retrieve()
            .awaitBody<ModelTrainingResponse>()
    }
}

/**
 * Model information
 */
data class ModelInfo(
    val modelId: String,
    val modelType: String,
    val predictionType: PredictionType,
    val accuracy: Double,
    val createdAt: java.time.Instant,
    val lastUpdated: java.time.Instant,
    val trainingSamples: Int
)

/**
 * Exception for ML service errors
 */
class MlServiceException(
    message: String,
    val errorCode: String? = null,
    cause: Throwable? = null
) : RuntimeException(message, cause)

/**
 * Exception for ML service unavailable
 */
class MlServiceUnavailableException(
    message: String = "ML prediction service is unavailable",
    cause: Throwable? = null
) : RuntimeException(message, cause)

/**
 * Exception for invalid prediction request
 */
class InvalidPredictionRequestException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)