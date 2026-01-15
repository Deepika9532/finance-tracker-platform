package com.example.services.predictions

import com.example.models.Prediction
import com.example.models.PredictionStatus
import com.example.repositories.PredictionRepository
import com.example.repositories.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class GetPredictionsService(
    private val predictionRepository: PredictionRepository,
    private val userRepository: UserRepository
) {
    
    @Transactional(readOnly = true)
    fun getPredictionById(predictionId: Long, userId: Long): Prediction {
        val prediction = predictionRepository.findById(predictionId)
            .orElseThrow { IllegalArgumentException("Prediction not found with id: $predictionId") }
        
        // Verify the prediction belongs to the user
        if (prediction.userId != userId) {
            throw IllegalAccessException("You don't have permission to view this prediction")
        }
        
        return prediction
    }
    
    @Transactional(readOnly = true)
    fun getUserPredictions(
        userId: Long,
        status: PredictionStatus? = null,
        limit: Int = 50,
        offset: Int = 0
    ): List<Prediction> {
        // Verify user exists
        userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        return if (status != null) {
            predictionRepository.findByUserIdAndStatus(userId, status, limit, offset)
        } else {
            predictionRepository.findByUserId(userId, limit, offset)
        }
    }
    
    @Transactional(readOnly = true)
    fun getActivePredictions(userId: Long): List<Prediction> {
        return predictionRepository.findByUserIdAndStatus(
            userId, 
            PredictionStatus.ACTIVE,
            limit = 100,
            offset = 0
        )
    }
    
    @Transactional(readOnly = true)
    fun getPendingPredictions(userId: Long): List<Prediction> {
        return predictionRepository.findByUserIdAndStatus(
            userId,
            PredictionStatus.PENDING,
            limit = 100,
            offset = 0
        )
    }
    
    @Transactional(readOnly = true)
    fun getRecentPredictions(userId: Long, days: Int = 7): List<Prediction> {
        val fromDate = LocalDateTime.now().minusDays(days.toLong())
        return predictionRepository.findByUserIdAndCreatedAfter(userId, fromDate)
    }
    
    @Transactional(readOnly = true)
    fun getPredictionsByCategory(
        userId: Long,
        category: String,
        limit: Int = 50,
        offset: Int = 0
    ): List<Prediction> {
        return predictionRepository.findByUserIdAndCategory(userId, category, limit, offset)
    }
    
    @Transactional(readOnly = true)
    fun getPredictionStats(userId: Long): PredictionStats {
        val allPredictions = predictionRepository.findByUserId(userId, limit = 10000, offset = 0)
        
        val totalCount = allPredictions.size
        val activeCount = allPredictions.count { it.status == PredictionStatus.ACTIVE }
        val completedCount = allPredictions.count { it.status == PredictionStatus.COMPLETED }
        val accurateCount = allPredictions.count { 
            it.status == PredictionStatus.COMPLETED && it.wasAccurate == true 
        }
        
        val accuracyRate = if (completedCount > 0) {
            (accurateCount.toDouble() / completedCount.toDouble()) * 100
        } else {
            0.0
        }
        
        return PredictionStats(
            totalPredictions = totalCount,
            activePredictions = activeCount,
            completedPredictions = completedCount,
            accuratePredictions = accurateCount,
            accuracyRate = accuracyRate
        )
    }
}

data class PredictionStats(
    val totalPredictions: Int,
    val activePredictions: Int,
    val completedPredictions: Int,
    val accuratePredictions: Int,
    val accuracyRate: Double
)