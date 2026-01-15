package com.finance.tracker.application.service.predictions

import com.finance.tracker.domain.entities.User
import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.infrastructure.ml.MlPredictionClient
import com.finance.tracker.infrastructure.ml.models.PredictionRequest
import com.finance.tracker.infrastructure.ml.models.AnomalyDetectionRequest
import org.springframework.stereotype.Service
import java.util.*

@Service
class PredictionService(
    private val mlPredictionClient: MlPredictionClient,
    private val transactionRepository: TransactionRepository
) {
    
    /**
     * Get spending predictions for a user
     */
    suspend fun getSpendingPredictions(userId: UUID): Map<String, Any> {
        try {
            // Fetch recent transaction data for the user
            val recentTransactions = transactionRepository.findByUserId(userId)
            
            // Prepare transaction data for ML service
            val transactionData = recentTransactions.map { transaction ->
                mapOf(
                    "id" to transaction.id.toString(),
                    "amount" to transaction.amount,
                    "type" to transaction.transactionType.name,
                    "category" to transaction.category.name,
                    "date" to transaction.date.toString(),
                    "description" to transaction.description
                )
            }
            
            // Create prediction request
            val request = PredictionRequest(
                userId = userId.toString(),
                transactionData = transactionData,
                predictionType = "spending"
            )
            
            // Get prediction from ML service
            val response = mlPredictionClient.predict(request)
            
            return mapOf(
                "success" to true,
                "predictions" to response.predictions,
                "confidence" to response.confidence,
                "timestamp" to response.timestamp
            )
        } catch (e: Exception) {
            return mapOf(
                "success" to false,
                "error" to e.message,
                "timestamp" to java.time.LocalDateTime.now()
            )
        }
    }
    
    /**
     * Detect anomalies in user transactions
     */
    suspend fun detectAnomalies(userId: UUID): Map<String, Any> {
        try {
            // Fetch recent transaction data for the user
            val recentTransactions = transactionRepository.findByUserId(userId)
            
            // Prepare transaction data for ML service
            val transactionData = recentTransactions.map { transaction ->
                mapOf(
                    "id" to transaction.id.toString(),
                    "amount" to transaction.amount,
                    "type" to transaction.transactionType.name,
                    "category" to transaction.category.name,
                    "date" to transaction.date.toString(),
                    "description" to transaction.description,
                    "paymentMethod" to transaction.paymentMethod
                )
            }
            
            // Create anomaly detection request
            val request = AnomalyDetectionRequest(
                userId = userId.toString(),
                transactionData = transactionData
            )
            
            // Get anomaly detection from ML service
            val response = mlPredictionClient.detectAnomalies(request)
            
            return mapOf(
                "success" to true,
                "anomalies" to response.anomalies,
                "anomalyCount" to response.anomalyCount,
                "confidence" to response.confidence,
                "timestamp" to response.timestamp
            )
        } catch (e: Exception) {
            return mapOf(
                "success" to false,
                "error" to e.message,
                "timestamp" to java.time.LocalDateTime.now()
            )
        }
    }
    
    /**
     * Get comprehensive financial insights for a user
     */
    suspend fun getFinancialInsights(userId: UUID): Map<String, Any> {
        val predictions = getSpendingPredictions(userId)
        val anomalies = detectAnomalies(userId)
        
        return mapOf(
            "predictions" to predictions,
            "anomalies" to anomalies,
            "userId" to userId,
            "generatedAt" to java.time.LocalDateTime.now()
        )
    }
}