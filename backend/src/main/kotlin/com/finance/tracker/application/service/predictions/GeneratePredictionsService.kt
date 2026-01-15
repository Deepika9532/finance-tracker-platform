package com.example.services.predictions

import com.example.models.Prediction
import com.example.models.PredictionStatus
import com.example.models.PredictionType
import com.example.repositories.PredictionRepository
import com.example.repositories.UserRepository
import com.example.services.ai.AIService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class GeneratePredictionsService(
    private val predictionRepository: PredictionRepository,
    private val userRepository: UserRepository,
    private val aiService: AIService
) {
    
    @Transactional
    fun generatePrediction(request: PredictionRequest, userId: Long): Prediction {
        // Verify user exists
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        // Validate request
        validatePredictionRequest(request)
        
        // Generate prediction using AI
        val aiPrediction = aiService.generatePrediction(
            context = request.context,
            category = request.category,
            timeframe = request.timeframe,
            userPreferences = user.preferences
        )
        
        // Create prediction entity
        val prediction = Prediction(
            userId = userId,
            title = request.title ?: generateTitle(request.context),
            description = aiPrediction.description,
            category = request.category,
            predictionType = request.type,
            predictedOutcome = aiPrediction.outcome,
            confidence = aiPrediction.confidence,
            reasoning = aiPrediction.reasoning,
            targetDate = request.targetDate,
            status = PredictionStatus.ACTIVE,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
            metadata = request.metadata
        )
        
        return predictionRepository.save(prediction)
    }
    
    @Transactional
    fun generateBulkPredictions(requests: List<PredictionRequest>, userId: Long): List<Prediction> {
        // Verify user exists
        userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        if (requests.size > 50) {
            throw IllegalArgumentException("Cannot generate more than 50 predictions at once")
        }
        
        return requests.map { request ->
            generatePrediction(request, userId)
        }
    }
    
    @Transactional
    fun regeneratePrediction(predictionId: Long, userId: Long): Prediction {
        // Get existing prediction
        val existingPrediction = predictionRepository.findById(predictionId)
            .orElseThrow { IllegalArgumentException("Prediction not found with id: $predictionId") }
        
        // Verify ownership
        if (existingPrediction.userId != userId) {
            throw IllegalAccessException("You don't have permission to modify this prediction")
        }
        
        // Create new prediction request from existing data
        val request = PredictionRequest(
            context = existingPrediction.description,
            category = existingPrediction.category,
            type = existingPrediction.predictionType,
            targetDate = existingPrediction.targetDate,
            timeframe = calculateTimeframe(existingPrediction.targetDate),
            title = existingPrediction.title
        )
        
        // Mark old prediction as superseded
        existingPrediction.status = PredictionStatus.SUPERSEDED
        existingPrediction.updatedAt = LocalDateTime.now()
        predictionRepository.save(existingPrediction)
        
        // Generate new prediction
        return generatePrediction(request, userId)
    }
    
    @Transactional
    fun updatePrediction(
        predictionId: Long,
        userId: Long,
        updates: PredictionUpdateRequest
    ): Prediction {
        val prediction = predictionRepository.findById(predictionId)
            .orElseThrow { IllegalArgumentException("Prediction not found with id: $predictionId") }
        
        // Verify ownership
        if (prediction.userId != userId) {
            throw IllegalAccessException("You don't have permission to modify this prediction")
        }
        
        // Apply updates
        updates.title?.let { prediction.title = it }
        updates.description?.let { prediction.description = it }
        updates.category?.let { prediction.category = it }
        updates.targetDate?.let { prediction.targetDate = it }
        updates.status?.let { prediction.status = it }
        updates.metadata?.let { prediction.metadata = it }
        
        prediction.updatedAt = LocalDateTime.now()
        
        return predictionRepository.save(prediction)
    }
    
    @Transactional
    fun deletePrediction(predictionId: Long, userId: Long) {
        val prediction = predictionRepository.findById(predictionId)
            .orElseThrow { IllegalArgumentException("Prediction not found with id: $predictionId") }
        
        // Verify ownership
        if (prediction.userId != userId) {
            throw IllegalAccessException("You don't have permission to delete this prediction")
        }
        
        predictionRepository.delete(prediction)
    }
    
    private fun validatePredictionRequest(request: PredictionRequest) {
        require(request.context.isNotBlank()) { "Context cannot be empty" }
        require(request.category.isNotBlank()) { "Category cannot be empty" }
        require(request.targetDate.isAfter(LocalDateTime.now())) { 
            "Target date must be in the future" 
        }
    }
    
    private fun generateTitle(context: String): String {
        // Extract first 50 characters or first sentence as title
        val firstSentence = context.split(". ").firstOrNull() ?: context
        return if (firstSentence.length > 50) {
            firstSentence.substring(0, 47) + "..."
        } else {
            firstSentence
        }
    }
    
    private fun calculateTimeframe(targetDate: LocalDateTime): String {
        val days = java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), targetDate)
        return when {
            days <= 7 -> "short_term"
            days <= 30 -> "medium_term"
            else -> "long_term"
        }
    }
}

data class PredictionRequest(
    val context: String,
    val category: String,
    val type: PredictionType,
    val targetDate: LocalDateTime,
    val timeframe: String,
    val title: String? = null,
    val metadata: Map<String, Any>? = null
)

data class PredictionUpdateRequest(
    val title: String? = null,
    val description: String? = null,
    val category: String? = null,
    val targetDate: LocalDateTime? = null,
    val status: PredictionStatus? = null,
    val metadata: Map<String, Any>? = null
)