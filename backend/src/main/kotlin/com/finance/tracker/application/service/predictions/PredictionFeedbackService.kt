package com.example.services.predictions

import com.example.models.Prediction
import com.example.models.PredictionFeedback
import com.example.models.PredictionStatus
import com.example.repositories.PredictionRepository
import com.example.repositories.PredictionFeedbackRepository
import com.example.services.ai.AILearningService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class PredictionFeedbackService(
    private val predictionRepository: PredictionRepository,
    private val feedbackRepository: PredictionFeedbackRepository,
    private val aiLearningService: AILearningService
) {
    
    @Transactional
    fun submitFeedback(
        predictionId: Long,
        userId: Long,
        feedback: FeedbackSubmission
    ): PredictionFeedback {
        val prediction = predictionRepository.findById(predictionId)
            .orElseThrow { IllegalArgumentException("Prediction not found with id: $predictionId") }
        
        // Verify ownership
        if (prediction.userId != userId) {
            throw IllegalAccessException("You don't have permission to provide feedback on this prediction")
        }
        
        // Create feedback entity
        val predictionFeedback = PredictionFeedback(
            predictionId = predictionId,
            userId = userId,
            wasAccurate = feedback.wasAccurate,
            accuracyScore = feedback.accuracyScore,
            actualOutcome = feedback.actualOutcome,
            comments = feedback.comments,
            improvementSuggestions = feedback.improvementSuggestions,
            createdAt = LocalDateTime.now()
        )
        
        val savedFeedback = feedbackRepository.save(predictionFeedback)
        
        // Update prediction with feedback
        updatePredictionWithFeedback(prediction, feedback)
        
        // Send feedback to AI learning service for model improvement
        aiLearningService.processFeedback(
            predictionId = predictionId,
            predictedOutcome = prediction.predictedOutcome,
            actualOutcome = feedback.actualOutcome,
            wasAccurate = feedback.wasAccurate,
            context = prediction.description,
            reasoning = prediction.reasoning
        )
        
        return savedFeedback
    }
    
    @Transactional
    fun markPredictionComplete(
        predictionId: Long,
        userId: Long,
        wasAccurate: Boolean,
        actualOutcome: String? = null
    ): Prediction {
        val prediction = predictionRepository.findById(predictionId)
            .orElseThrow { IllegalArgumentException("Prediction not found with id: $predictionId") }
        
        // Verify ownership
        if (prediction.userId != userId) {
            throw IllegalAccessException("You don't have permission to complete this prediction")
        }
        
        prediction.status = PredictionStatus.COMPLETED
        prediction.wasAccurate = wasAccurate
        prediction.actualOutcome = actualOutcome
        prediction.completedAt = LocalDateTime.now()
        prediction.updatedAt = LocalDateTime.now()
        
        return predictionRepository.save(prediction)
    }
    
    @Transactional
    fun updateFeedback(
        feedbackId: Long,
        userId: Long,
        updates: FeedbackUpdateRequest
    ): PredictionFeedback {
        val feedback = feedbackRepository.findById(feedbackId)
            .orElseThrow { IllegalArgumentException("Feedback not found with id: $feedbackId") }
        
        // Verify ownership
        if (feedback.userId != userId) {
            throw IllegalAccessException("You don't have permission to update this feedback")
        }
        
        // Apply updates
        updates.wasAccurate?.let { feedback.wasAccurate = it }
        updates.accuracyScore?.let { feedback.accuracyScore = it }
        updates.actualOutcome?.let { feedback.actualOutcome = it }
        updates.comments?.let { feedback.comments = it }
        updates.improvementSuggestions?.let { feedback.improvementSuggestions = it }
        
        feedback.updatedAt = LocalDateTime.now()
        
        return feedbackRepository.save(feedback)
    }
    
    @Transactional(readOnly = true)
    fun getFeedbackForPrediction(predictionId: Long, userId: Long): List<PredictionFeedback> {
        val prediction = predictionRepository.findById(predictionId)
            .orElseThrow { IllegalArgumentException("Prediction not found with id: $predictionId") }
        
        // Verify ownership
        if (prediction.userId != userId) {
            throw IllegalAccessException("You don't have permission to view feedback for this prediction")
        }
        
        return feedbackRepository.findByPredictionId(predictionId)
    }
    
    @Transactional(readOnly = true)
    fun getUserFeedbackStats(userId: Long): FeedbackStats {
        val allFeedback = feedbackRepository.findByUserId(userId)
        
        val totalFeedback = allFeedback.size
        val accuratePredictions = allFeedback.count { it.wasAccurate == true }
        val inaccuratePredictions = allFeedback.count { it.wasAccurate == false }
        
        val avgAccuracyScore = if (allFeedback.isNotEmpty()) {
            allFeedback.mapNotNull { it.accuracyScore }.average()
        } else {
            0.0
        }
        
        return FeedbackStats(
            totalFeedbackSubmitted = totalFeedback,
            accuratePredictions = accuratePredictions,
            inaccuratePredictions = inaccuratePredictions,
            averageAccuracyScore = avgAccuracyScore
        )
    }
    
    @Transactional
    fun requestFeedback(predictionId: Long, userId: Long): FeedbackRequest {
        val prediction = predictionRepository.findById(predictionId)
            .orElseThrow { IllegalArgumentException("Prediction not found with id: $predictionId") }
        
        // Verify ownership
        if (prediction.userId != userId) {
            throw IllegalAccessException("You don't have permission to request feedback for this prediction")
        }
        
        // Check if prediction is eligible for feedback
        if (prediction.status != PredictionStatus.ACTIVE) {
            throw IllegalStateException("Can only request feedback for active predictions")
        }
        
        val now = LocalDateTime.now()
        val isOverdue = prediction.targetDate.isBefore(now)
        
        return FeedbackRequest(
            predictionId = predictionId,
            predictionTitle = prediction.title,
            predictedOutcome = prediction.predictedOutcome,
            targetDate = prediction.targetDate,
            isOverdue = isOverdue,
            suggestedQuestions = generateFeedbackQuestions(prediction)
        )
    }
    
    private fun updatePredictionWithFeedback(prediction: Prediction, feedback: FeedbackSubmission) {
        prediction.wasAccurate = feedback.wasAccurate
        prediction.actualOutcome = feedback.actualOutcome
        prediction.status = PredictionStatus.COMPLETED
        prediction.completedAt = LocalDateTime.now()
        prediction.updatedAt = LocalDateTime.now()
        
        predictionRepository.save(prediction)
    }
    
    private fun generateFeedbackQuestions(prediction: Prediction): List<String> {
        return listOf(
            "Was the prediction accurate?",
            "What was the actual outcome?",
            "How close was the prediction to reality? (1-10)",
            "What factors contributed to the accuracy or inaccuracy?",
            "What could improve future predictions in this area?"
        )
    }
}

data class FeedbackSubmission(
    val wasAccurate: Boolean,
    val accuracyScore: Int? = null,
    val actualOutcome: String,
    val comments: String? = null,
    val improvementSuggestions: String? = null
)

data class FeedbackUpdateRequest(
    val wasAccurate: Boolean? = null,
    val accuracyScore: Int? = null,
    val actualOutcome: String? = null,
    val comments: String? = null,
    val improvementSuggestions: String? = null
)

data class FeedbackStats(
    val totalFeedbackSubmitted: Int,
    val accuratePredictions: Int,
    val inaccuratePredictions: Int,
    val averageAccuracyScore: Double
)

data class FeedbackRequest(
    val predictionId: Long,
    val predictionTitle: String,
    val predictedOutcome: String,
    val targetDate: LocalDateTime,
    val isOverdue: Boolean,
    val suggestedQuestions: List<String>
)