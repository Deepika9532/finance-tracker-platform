// src/main/kotlin/com/finance/tracker/infrastructure/ml/service/MlPredictionServiceImpl.kt
package com.finance.tracker.infrastructure.ml.service

import com.finance.tracker.domain.entities.Prediction
import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.repository.PredictionRepository
import com.finance.tracker.domain.repository.TransactionRepository
import com.finance.tracker.infrastructure.ml.MlPredictionAdapter
import com.finance.tracker.infrastructure.ml.MlPredictionClient
import com.finance.tracker.infrastructure.ml.MlServiceException
import com.finance.tracker.infrastructure.ml.MlServiceUnavailableException
import com.finance.tracker.infrastructure.ml.models.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.*

/**
 * Service for ML-based predictions
 */
@Service
class MlPredictionServiceImpl(
    private val mlClient: MlPredictionClient,
    private val mlAdapter: MlPredictionAdapter,
    private val transactionRepository: TransactionRepository,
    private val predictionRepository: PredictionRepository
) {
    
    private val logger = LoggerFactory.getLogger(MlPredictionServiceImpl::class.java)
    
    /**
     * Create a prediction using ML
     */
    suspend fun createPrediction(
        userId: UUID,
        predictionType: Prediction.PredictionType,
        categoryId: UUID?,
        targetDate: LocalDate,
        lookbackDays: Int = 90
    ): Prediction {
        logger.info("Creating ML prediction for user $userId, type: $predictionType, target: $targetDate")
        
        try {
            // Check ML service health
            if (!mlClient.healthCheck()) {
                throw MlServiceUnavailableException()
            }
            
            // Get historical transactions
            val startDate = LocalDate.now().minusDays(lookbackDays.toLong())
            val transactions = getRelevantTransactions(userId, categoryId, startDate, predictionType)
            
            if (transactions.isEmpty()) {
                throw IllegalArgumentException("Insufficient historical data for prediction")
            }
            
            // Create ML request
            val additionalFeatures = buildAdditionalFeatures(userId, categoryId, transactions)
            val mlRequest = mlAdapter.toPredictionRequest(
                userId = userId,
                predictionType = predictionType,
                categoryId = categoryId,
                targetDate = targetDate,
                transactions = transactions,
                additionalFeatures = additionalFeatures
            )
            
            // Get prediction from ML service
            val mlResponse = mlClient.predict(mlRequest)
            
            // Convert to domain prediction
            val prediction = mlAdapter.toDomainPrediction(mlResponse, categoryId)
            
            // Save prediction
            return predictionRepository.save(prediction)
            
        } catch (e: MlServiceUnavailableException) {
            logger.error("ML service unavailable", e)
            throw e
        } catch (e: Exception) {
            logger.error("Error creating ML prediction", e)
            throw MlServiceException("Failed to create prediction: ${e.message}", cause = e)
        }
    }
    
    /**
     * Create time series predictions
     */
    suspend fun createTimeSeriesPredictions(
        userId: UUID,
        predictionType: Prediction.PredictionType,
        categoryId: UUID?,
        startDate: LocalDate,
        endDate: LocalDate,
        frequency: PredictionFrequency = PredictionFrequency.DAILY,
        lookbackDays: Int = 90
    ): List<Prediction> {
        logger.info("Creating time series predictions for user $userId from $startDate to $endDate")
        
        try {
            // Get historical transactions
            val historicalStartDate = LocalDate.now().minusDays(lookbackDays.toLong())
            val transactions = getRelevantTransactions(userId, categoryId, historicalStartDate, predictionType)
            
            if (transactions.isEmpty()) {
                throw IllegalArgumentException("Insufficient historical data for time series prediction")
            }
            
            // Create time series request
            val mlRequest = mlAdapter.toTimeSeriesPredictionRequest(
                userId = userId,
                predictionType = predictionType,
                categoryId = categoryId,
                startDate = startDate,
                endDate = endDate,
                transactions = transactions,
                frequency = frequency
            )
            
            // Get predictions from ML service
            val mlResponse = mlClient.predictTimeSeries(mlRequest)
            
            // Convert to domain predictions
            val predictions = mlAdapter.toDomainPredictions(mlResponse, categoryId)
            
            // Save all predictions
            return predictions.map { predictionRepository.save(it) }
            
        } catch (e: Exception) {
            logger.error("Error creating time series predictions", e)
            throw MlServiceException("Failed to create time series predictions: ${e.message}", cause = e)
        }
    }
    
    /**
     * Create multiple predictions in batch
     */
    suspend fun createBatchPredictions(
        requests: List<BatchPredictionRequestData>
    ): BatchPredictionResult = coroutineScope {
        logger.info("Creating batch predictions for ${requests.size} requests")
        
        val predictions = mutableListOf<Prediction>()
        val errors = mutableListOf<String>()
        
        try {
            // Create ML requests
            val mlRequests = requests.map { request ->
                val transactions = getRelevantTransactions(
                    request.userId,
                    request.categoryId,
                    LocalDate.now().minusDays(90),
                    request.predictionType
                )
                
                mlAdapter.toPredictionRequest(
                    userId = request.userId,
                    predictionType = request.predictionType,
                    categoryId = request.categoryId,
                    targetDate = request.targetDate,
                    transactions = transactions
                )
            }
            
            // Send batch request to ML service
            val batchRequest = mlAdapter.toBatchPredictionRequest(mlRequests, parallelProcessing = true)
            val batchResponse = mlClient.batchPredict(batchRequest)
            
            // Process successful predictions
            batchResponse.predictions.forEach { mlResponse ->
                try {
                    val request = requests.find { it.userId == mlResponse.userId }
                    val prediction = mlAdapter.toDomainPrediction(mlResponse, request?.categoryId)
                    predictions.add(predictionRepository.save(prediction))
                } catch (e: Exception) {
                    errors.add("Failed to save prediction for user ${mlResponse.userId}: ${e.message}")
                }
            }
            
            // Process errors
            batchResponse.errors.forEach { error ->
                errors.add("Request ${error.requestIndex}: ${error.errorMessage}")
            }
            
        } catch (e: Exception) {
            logger.error("Error in batch prediction", e)
            errors.add("Batch prediction failed: ${e.message}")
        }
        
        BatchPredictionResult(
            predictions = predictions,
            successCount = predictions.size,
            errorCount = errors.size,
            errors = errors
        )
    }
    
    /**
     * Detect anomalies in user transactions
     */
    suspend fun detectAnomalies(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        sensitivity: Double = 0.95
    ): AnomalyDetectionResult {
        logger.info("Detecting anomalies for user $userId from $startDate to $endDate")
        
        try {
            // Get transactions
            val transactions = transactionRepository.findByDateRange(userId, startDate, endDate)
            
            if (transactions.isEmpty()) {
                return AnomalyDetectionResult(emptyList(), 0, 0.0)
            }
            
            // Create anomaly detection request
            val mlRequest = mlAdapter.toAnomalyDetectionRequest(
                userId = userId,
                transactions = transactions,
                sensitivity = sensitivity
            )
            
            // Detect anomalies
            val mlResponse = mlClient.detectAnomalies(mlRequest)
            
            // Convert to result
            val anomalies = mlResponse.anomaliesDetected.map { detail ->
                AnomalyInfo(
                    date = detail.date,
                    amount = detail.amount,
                    anomalyScore = detail.anomalyScore,
                    anomalyType = detail.anomalyType.name,
                    description = detail.description
                )
            }
            
            return AnomalyDetectionResult(
                anomalies = anomalies,
                totalTransactions = mlResponse.totalTransactions,
                anomalyRate = mlResponse.anomalyRate
            )
            
        } catch (e: Exception) {
            logger.error("Error detecting anomalies", e)
            throw MlServiceException("Failed to detect anomalies: ${e.message}", cause = e)
        }
    }
    
    /**
     * Train a custom model for a user
     */
    suspend fun trainUserModel(
        userId: UUID,
        modelType: String,
        lookbackDays: Int = 180,
        validationSplit: Double = 0.2
    ): ModelTrainingResult {
        logger.info("Training custom model for user $userId, type: $modelType")
        
        try {
            // Get historical transactions
            val startDate = LocalDate.now().minusDays(lookbackDays.toLong())
            val transactions = transactionRepository.findByDateRange(userId, startDate, LocalDate.now())
            
            if (transactions.size < 30) {
                throw IllegalArgumentException("Insufficient data for model training (minimum 30 transactions required)")
            }
            
            // Create training request
            val mlRequest = mlAdapter.toModelTrainingRequest(
                userId = userId,
                modelType = modelType,
                transactions = transactions,
                validationSplit = validationSplit
            )
            
            // Train model
            val mlResponse = mlClient.trainModel(mlRequest)
            
            return ModelTrainingResult(
                modelId = mlResponse.modelId,
                modelType = mlResponse.modelType,
                trainingAccuracy = mlResponse.trainingAccuracy,
                validationAccuracy = mlResponse.validationAccuracy,
                trainingSamples = mlResponse.trainingSamples,
                trainingTimeMs = mlResponse.trainingTimeMs
            )
            
        } catch (e: Exception) {
            logger.error("Error training model", e)
            throw MlServiceException("Failed to train model: ${e.message}", cause = e)
        }
    }
    
    /**
     * Get feature importance for predictions
     */
    suspend fun getFeatureImportance(
        userId: UUID,
        predictionType: Prediction.PredictionType
    ): Map<String, Double> {
        logger.info("Getting feature importance for user $userId, type: $predictionType")
        
        try {
            val mlRequest = FeatureImportanceRequest(
                userId = userId,
                predictionType = mlAdapter.toPredictionType(predictionType)
            )
            
            val mlResponse = mlClient.getFeatureImportance(mlRequest)
            
            return mlResponse.featureImportance
            
        } catch (e: Exception) {
            logger.error("Error getting feature importance", e)
            throw MlServiceException("Failed to get feature importance: ${e.message}", cause = e)
        }
    }
    
    /**
     * Verify ML service health
     */
    suspend fun checkServiceHealth(): Boolean {
        return try {
            mlClient.healthCheck()
        } catch (e: Exception) {
            logger.warn("ML service health check failed", e)
            false
        }
    }
    
    /**
     * Get relevant transactions for prediction
     */
    private suspend fun getRelevantTransactions(
        userId: UUID,
        categoryId: UUID?,
        startDate: LocalDate,
        predictionType: Prediction.PredictionType
    ): List<Transaction> {
        return if (categoryId != null) {
            transactionRepository.findByUserIdAndCategory(userId, categoryId)
                .filter { it.transactionDate >= startDate }
        } else {
            val transactionType = when (predictionType) {
                Prediction.PredictionType.EXPENSE,
                Prediction.PredictionType.CATEGORY_SPENDING -> Transaction.TransactionType.EXPENSE
                Prediction.PredictionType.INCOME -> Transaction.TransactionType.INCOME
                else -> null
            }
            
            transactionRepository.findByUserIdAndDateRange(
                userId = userId,
                startDate = startDate,
                endDate = LocalDate.now(),
                type = transactionType
            )
        }
    }
    
    /**
     * Build additional features for prediction
     */
    private suspend fun buildAdditionalFeatures(
        userId: UUID,
        categoryId: UUID?,
        transactions: List<Transaction>
    ): Map<String, Any> {
        val features = mutableMapOf<String, Any>()
        
        // Day of week patterns
        val dayOfWeekCounts = transactions.groupingBy { it.transactionDate.dayOfWeek }.eachCount()
        features["most_frequent_day"] = dayOfWeekCounts.maxByOrNull { it.value }?.key?.name ?: "UNKNOWN"
        
        // Monthly patterns
        val monthCounts = transactions.groupingBy { it.transactionDate.month }.eachCount()
        features["most_frequent_month"] = monthCounts.maxByOrNull { it.value }?.key?.name ?: "UNKNOWN"
        
        // Recurring transaction ratio
        val recurringCount = transactions.count { it.isRecurring }
        features["recurring_ratio"] = if (transactions.isNotEmpty()) {
            recurringCount.toDouble() / transactions.size
        } else {
            0.0
        }
        
        return features
    }
    
    private fun mlAdapter.toPredictionType(domainType: Prediction.PredictionType): PredictionType {
        return when (domainType) {
            Prediction.PredictionType.EXPENSE -> PredictionType.EXPENSE
            Prediction.PredictionType.INCOME -> PredictionType.INCOME
            Prediction.PredictionType.SAVINGS -> PredictionType.SAVINGS
            Prediction.PredictionType.BUDGET_UTILIZATION -> PredictionType.BUDGET_UTILIZATION
            Prediction.PredictionType.CATEGORY_SPENDING -> PredictionType.CATEGORY_SPENDING
            Prediction.PredictionType.MONTHLY_TOTAL -> PredictionType.MONTHLY_TOTAL
        }
    }
}

/**
 * Data class for batch prediction request
 */
data class BatchPredictionRequestData(
    val userId: UUID,
    val predictionType: Prediction.PredictionType,
    val categoryId: UUID?,
    val targetDate: LocalDate
)

/**
 * Result of batch predictions
 */
data class BatchPredictionResult(
    val predictions: List<Prediction>,
    val successCount: Int,
    val errorCount: Int,
    val errors: List<String>
)

/**
 * Anomaly information
 */
data class AnomalyInfo(
    val date: LocalDate,
    val amount: java.math.BigDecimal,
    val anomalyScore: Double,
    val anomalyType: String,
    val description: String
)

/**
 * Anomaly detection result
 */
data class AnomalyDetectionResult(
    val anomalies: List<AnomalyInfo>,
    val totalTransactions: Int,
    val anomalyRate: Double
)

/**
 * Model training result
 */
data class ModelTrainingResult(
    val modelId: String,
    val modelType: String,
    val trainingAccuracy: Double,
    val validationAccuracy: Double,
    val trainingSamples: Int,
    val trainingTimeMs: Long
)