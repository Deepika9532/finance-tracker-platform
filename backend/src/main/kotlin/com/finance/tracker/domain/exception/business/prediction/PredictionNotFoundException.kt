package com.financetracker.exception.prediction

import com.financetracker.exception.DomainException
import java.time.LocalDate

/**
 * Thrown when a prediction cannot be found by the provided identifier or criteria
 */
class PredictionNotFoundException(
    predictionId: String? = null,
    userId: String? = null,
    predictionType: String? = null,
    targetDate: LocalDate? = null
) : DomainException(
    message = buildMessage(predictionId, userId, predictionType, targetDate),
    code = "PREDICTION_NOT_FOUND",
    details = buildDetails(predictionId, userId, predictionType, targetDate)
) {
    companion object {
        private fun buildMessage(
            predictionId: String?,
            userId: String?,
            predictionType: String?,
            targetDate: LocalDate?
        ): String {
            return when {
                predictionId != null -> 
                    "Prediction with ID '$predictionId' not found"
                userId != null && predictionType != null && targetDate != null -> 
                    "Prediction of type '$predictionType' for user '$userId' on $targetDate not found"
                userId != null && predictionType != null -> 
                    "Prediction of type '$predictionType' for user '$userId' not found"
                userId != null -> 
                    "No predictions found for user '$userId'"
                else -> "Prediction not found"
            }
        }
        
        private fun buildDetails(
            predictionId: String?,
            userId: String?,
            predictionType: String?,
            targetDate: LocalDate?
        ): Map<String, Any> {
            val details = mutableMapOf<String, Any>()
            predictionId?.let { details["predictionId"] = it }
            userId?.let { details["userId"] = it }
            predictionType?.let { details["predictionType"] = it }
            targetDate?.let { details["targetDate"] = it.toString() }
            details["entityType"] = "PREDICTION"
            return details
        }
    }
    
    constructor(predictionId: Long) : this(predictionId.toString())
    constructor(predictionId: Long, userId: String) : this(predictionId.toString(), userId)
}