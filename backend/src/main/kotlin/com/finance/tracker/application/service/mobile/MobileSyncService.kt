package com.finance.tracker.application.service.mobile

import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.entities.User
import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.infrastructure.ml.MlPredictionClient
import com.finance.tracker.infrastructure.ml.models.PredictionRequest
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.*

@Service
class MobileSyncService(
    private val transactionRepository: TransactionRepository,
    private val mlPredictionClient: MlPredictionClient
) {
    
    /**
     * Sync transactions from mobile app to backend
     */
    suspend fun syncTransactionsFromMobile(
        user: User,
        transactions: List<Transaction>
    ): Map<String, Any> {
        val syncedTransactions = mutableListOf<Transaction>()
        val errors = mutableListOf<String>()
        
        transactions.forEach { transaction ->
            try {
                // Ensure the transaction belongs to the user
                transaction.user = user
                val savedTransaction = transactionRepository.save(transaction)
                syncedTransactions.add(savedTransaction)
            } catch (e: Exception) {
                errors.add("Failed to sync transaction ${transaction.id}: ${e.message}")
            }
        }
        
        // Trigger ML predictions for the user after sync
        triggerMlPredictions(user.id.toString())
        
        return mapOf(
            "syncedCount" to syncedTransactions.size,
            "totalCount" to transactions.size,
            "errors" to errors,
            "success" to errors.isEmpty()
        )
    }
    
    /**
     * Get transactions for mobile app
     */
    fun getTransactionsForMobile(
        userId: UUID,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null
    ): List<Transaction> {
        return if (startDate != null && endDate != null) {
            transactionRepository.findByUserIdAndDateBetween(userId, startDate, endDate)
        } else {
            transactionRepository.findByUserId(userId)
        }
    }
    
    /**
     * Trigger ML predictions for a user
     */
    private suspend fun triggerMlPredictions(userId: String) {
        try {
            val request = PredictionRequest(
                userId = userId,
                transactionData = emptyList(), // Would typically include recent transaction data
                predictionType = "spending"
            )
            mlPredictionClient.predict(request)
        } catch (e: Exception) {
            // Log error but don't fail the sync operation
            println("ML prediction failed for user $userId: ${e.message}")
        }
    }
    
    /**
     * Get ML-driven insights for mobile app
     */
    suspend fun getInsightsForMobile(userId: String): Map<String, Any> {
        val insights = mutableMapOf<String, Any>()
        
        try {
            // Get spending predictions
            val predictionRequest = PredictionRequest(
                userId = userId,
                transactionData = emptyList(),
                predictionType = "spending"
            )
            val prediction = mlPredictionClient.predict(predictionRequest)
            insights["predictions"] = prediction
            
            // Get anomaly detection
            val anomalyRequest = com.finance.tracker.infrastructure.ml.models.AnomalyDetectionRequest(
                userId = userId,
                transactionData = emptyList()
            )
            val anomalies = mlPredictionClient.detectAnomalies(anomalyRequest)
            insights["anomalies"] = anomalies
        } catch (e: Exception) {
            insights["error"] = "Failed to fetch insights: ${e.message}"
        }
        
        return insights
    }
}