// src/main/kotlin/com/finance/tracker/api/dto/response/prediction/PredictionResponse.kt
package com.finance.tracker.api.dto.response.prediction

import com.finance.tracker.domain.entities.MLPrediction
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

data class PredictionResponse(
    val id: Long,
    val predictionType: String,
    val predictionData: Map<String, Any>,
    val confidenceScore: Double? = null,
    val modelVersion: String? = null,
    val predictionDate: LocalDate,
    val targetMonth: String? = null,
    val actualOutcome: Map<String, Any>? = null,
    val accuracyScore: Double? = null,
    val status: String,
    val metadata: Map<String, Any>? = null,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    companion object {
        fun fromPrediction(prediction: MLPrediction): PredictionResponse {
            return PredictionResponse(
                id = prediction.id!!,
                predictionType = prediction.predictionType,
                predictionData = prediction.predictionData,
                confidenceScore = prediction.confidenceScore,
                modelVersion = prediction.modelVersion,
                predictionDate = prediction.predictionDate,
                targetMonth = prediction.targetMonth,
                actualOutcome = prediction.actualOutcome,
                accuracyScore = prediction.accuracyScore,
                status = prediction.status,
                metadata = prediction.metadata,
                createdAt = prediction.createdAt,
                updatedAt = prediction.updatedAt
            )
        }
    }
}