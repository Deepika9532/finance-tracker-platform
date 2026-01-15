// src/main/kotlin/com/finance/tracker/infrastructure/ml/MlPredictionAdapter.kt
package com.finance.tracker.infrastructure.ml

import com.finance.tracker.domain.entities.Prediction
import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.infrastructure.ml.models.*
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

/**
 * Adapter to convert between domain models and ML service models
 */
@Component
class MlPredictionAdapter {
    
    /**
     * Convert domain Prediction to ML PredictionRequest
     */
    fun toPredictionRequest(
        userId: UUID,
        predictionType: Prediction.PredictionType,
        categoryId: UUID?,
        targetDate: LocalDate,
        transactions: List<Transaction>,
        additionalFeatures: Map<String, Any> = emptyMap()
    ): PredictionRequest {
        val historicalData = transactions.map { toHistoricalDataPoint(it) }
        
        val features = buildMap {
            putAll(additionalFeatures)
            put("transaction_count", transactions.size)
            put("date_range_days", calculateDateRange(transactions))
            
            // Calculate aggregate statistics
            val amounts = transactions.map { it.amount.value }
            if (amounts.isNotEmpty()) {
                put("avg_amount", amounts.average())
                put("max_amount", amounts.maxOrNull() ?: BigDecimal.ZERO)
                put("min_amount", amounts.minOrNull() ?: BigDecimal.ZERO)
                put("total_amount", amounts.fold(BigDecimal.ZERO) { acc, v -> acc + v })
            }
        }
        
        return PredictionRequest(
            userId = userId,
            predictionType = toPredictionType(predictionType),
            categoryId = categoryId,
            targetDate = targetDate,
            historicalData = historicalData,
            features = features,
            algorithm = null, // Let ML service decide
            confidenceThreshold = 0.7
        )
    }
    
    /**
     * Convert domain Transaction to HistoricalDataPoint
     */
    fun toHistoricalDataPoint(transaction: Transaction): HistoricalDataPoint {
        return HistoricalDataPoint(
            date = transaction.transactionDate,
            amount = transaction.amount.value,
            categoryId = transaction.category?.id,
            type = transaction.type.name.lowercase(),
            metadata = mapOf(
                "description" to (transaction.description ?: ""),
                "merchant" to (transaction.merchant ?: ""),
                "is_recurring" to transaction.isRecurring
            )
        )
    }
    
    /**
     * Convert ML PredictionResponse to domain Prediction
     */
    fun toDomainPrediction(
        response: PredictionResponse,
        categoryId: UUID?
    ): Prediction {
        return Prediction(
            id = response.predictionId,
            userId = response.userId,
            type = toDomainPredictionType(response.predictionType),
            category = null, // Will be loaded separately
            predictedAmount = com.finance.tracker.domain.valueobjects.Money(response.predictedAmount),
            actualAmount = null,
            confidenceScore = response.confidenceScore,
            predictionDate = LocalDate.now(),
            targetDate = response.targetDate,
            algorithm = response.algorithm,
            features = response.featuresUsed,
            notes = buildPredictionNotes(response),
            isAccurate = null,
            accuracyDelta = null,
            createdAt = response.timestamp,
            updatedAt = response.timestamp
        )
    }
    
    /**
     * Create time series prediction request
     */
    fun toTimeSeriesPredictionRequest(
        userId: UUID,
        predictionType: Prediction.PredictionType,
        categoryId: UUID?,
        startDate: LocalDate,
        endDate: LocalDate,
        transactions: List<Transaction>,
        frequency: PredictionFrequency = PredictionFrequency.DAILY
    ): TimeSeriesPredictionRequest {
        val historicalData = transactions.map { toHistoricalDataPoint(it) }
        
        return TimeSeriesPredictionRequest(
            userId = userId,
            predictionType = toPredictionType(predictionType),
            categoryId = categoryId,
            startDate = startDate,
            endDate = endDate,
            historicalData = historicalData,
            frequency = frequency,
            includeConfidenceIntervals = true
        )
    }
    
    /**
     * Convert time series response to list of domain predictions
     */
    fun toDomainPredictions(
        response: TimeSeriesPredictionResponse,
        categoryId: UUID?
    ): List<Prediction> {
        return response.predictions.map { dataPoint ->
            Prediction(
                id = UUID.randomUUID(),
                userId = response.userId,
                type = toDomainPredictionType(response.predictionType),
                category = null,
                predictedAmount = com.finance.tracker.domain.valueobjects.Money(dataPoint.predictedAmount),
                actualAmount = null,
                confidenceScore = dataPoint.confidenceScore,
                predictionDate = LocalDate.now(),
                targetDate = dataPoint.date,
                algorithm = response.algorithm,
                features = mapOf(
                    "trend_direction" to response.trendAnalysis.trendDirection.name,
                    "trend_strength" to response.trendAnalysis.trendStrength,
                    "volatility" to response.trendAnalysis.volatility
                ),
                notes = "Part of time series prediction. Trend: ${response.trendAnalysis.trendDirection}",
                isAccurate = null,
                accuracyDelta = null,
                createdAt = response.timestamp,
                updatedAt = response.timestamp
            )
        }
    }
    
    /**
     * Create batch prediction request
     */
    fun toBatchPredictionRequest(
        requests: List<PredictionRequest>,
        parallelProcessing: Boolean = true
    ): BatchPredictionRequest {
        return BatchPredictionRequest(
            requests = requests,
            parallelProcessing = parallelProcessing
        )
    }
    
    /**
     * Create model training request
     */
    fun toModelTrainingRequest(
        userId: UUID,
        modelType: String,
        transactions: List<Transaction>,
        hyperparameters: Map<String, Any> = emptyMap(),
        validationSplit: Double = 0.2
    ): ModelTrainingRequest {
        val trainingData = transactions.map { toHistoricalDataPoint(it) }
        
        return ModelTrainingRequest(
            userId = userId,
            modelType = modelType,
            trainingData = trainingData,
            hyperparameters = hyperparameters,
            validationSplit = validationSplit
        )
    }
    
    /**
     * Create anomaly detection request
     */
    fun toAnomalyDetectionRequest(
        userId: UUID,
        transactions: List<Transaction>,
        sensitivity: Double = 0.95,
        detectionMethod: String = "isolation_forest"
    ): AnomalyDetectionRequest {
        val transactionData = transactions.map { toHistoricalDataPoint(it) }
        
        return AnomalyDetectionRequest(
            userId = userId,
            transactionData = transactionData,
            sensitivity = sensitivity,
            detectionMethod = detectionMethod
        )
    }
    
    /**
     * Convert domain prediction type to ML prediction type
     */
    private fun toPredictionType(domainType: Prediction.PredictionType): PredictionType {
        return when (domainType) {
            Prediction.PredictionType.EXPENSE -> PredictionType.EXPENSE
            Prediction.PredictionType.INCOME -> PredictionType.INCOME
            Prediction.PredictionType.SAVINGS -> PredictionType.SAVINGS
            Prediction.PredictionType.BUDGET_UTILIZATION -> PredictionType.BUDGET_UTILIZATION
            Prediction.PredictionType.CATEGORY_SPENDING -> PredictionType.CATEGORY_SPENDING
            Prediction.PredictionType.MONTHLY_TOTAL -> PredictionType.MONTHLY_TOTAL
        }
    }
    
    /**
     * Convert ML prediction type to domain prediction type
     */
    private fun toDomainPredictionType(mlType: PredictionType): Prediction.PredictionType {
        return when (mlType) {
            PredictionType.EXPENSE -> Prediction.PredictionType.EXPENSE
            PredictionType.INCOME -> Prediction.PredictionType.INCOME
            PredictionType.SAVINGS -> Prediction.PredictionType.SAVINGS
            PredictionType.BUDGET_UTILIZATION -> Prediction.PredictionType.BUDGET_UTILIZATION
            PredictionType.CATEGORY_SPENDING -> Prediction.PredictionType.CATEGORY_SPENDING
            PredictionType.MONTHLY_TOTAL -> Prediction.PredictionType.MONTHLY_TOTAL
        }
    }
    
    /**
     * Calculate date range in days
     */
    private fun calculateDateRange(transactions: List<Transaction>): Long {
        if (transactions.isEmpty()) return 0
        
        val dates = transactions.map { it.transactionDate }
        val minDate = dates.minOrNull() ?: return 0
        val maxDate = dates.maxOrNull() ?: return 0
        
        return java.time.temporal.ChronoUnit.DAYS.between(minDate, maxDate)
    }
    
    /**
     * Build prediction notes from response
     */
    private fun buildPredictionNotes(response: PredictionResponse): String {
        val notes = mutableListOf<String>()
        notes.add("Algorithm: ${response.algorithm}")
        notes.add("Model Version: ${response.modelVersion}")
        notes.add("Confidence: ${String.format("%.2f%%", response.confidenceScore * 100)}")
        
        response.confidenceInterval?.let {
            notes.add("Range: ${it.lowerBound} - ${it.upperBound}")
        }
        
        if (response.predictionMetadata.warnings.isNotEmpty()) {
            notes.add("Warnings: ${response.predictionMetadata.warnings.joinToString(", ")}")
        }
        
        return notes.joinToString(" | ")
    }
}